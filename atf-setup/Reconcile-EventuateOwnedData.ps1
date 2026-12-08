#Requires -Version 7.4
[CmdletBinding()]
param([Parameter(Mandatory)][string]$RuntimeDirectory,[Parameter(Mandatory)][string]$OriginalRunDirectory,
      [string]$ConfigPath="$PSScriptRoot/config/eventuate-live.json",[string]$OutputDirectory)
Import-Module "$PSScriptRoot/scripts/support/AtfSetup.psm1" -Force
Import-Module "$PSScriptRoot/scripts/support/EventuateLab.psm1" -Force
$ErrorActionPreference='Stop'
Assert-AtfEventuateCleanupPassword
$output=New-AtfSetupOutput $OutputDirectory
$config=Read-AtfEventuateConfig $ConfigPath
$capsule=Get-Content -LiteralPath "$RuntimeDirectory/capsule.json" -Raw|ConvertFrom-Json -AsHashtable
if((Get-FileHash -LiteralPath "$RuntimeDirectory/runtime.tar" -Algorithm SHA256).Hash.ToLowerInvariant() -cne $capsule.archiveSha256){throw 'Runtime capsule changed.'}
$original=Join-Path $output 'original'
$null=New-Item -ItemType Directory -Path "$original/native","$original/reports" -Force
foreach($name in @('run.json','source-inputs.json','profile.json','execution.json')){Copy-Item -LiteralPath "$OriginalRunDirectory/$name" -Destination $original}
foreach($file in Get-ChildItem -LiteralPath "$OriginalRunDirectory/native" -Filter 'TEST-*.xml' -File){Copy-Item -LiteralPath $file.FullName -Destination "$original/native/"}
foreach($file in Get-ChildItem -LiteralPath "$OriginalRunDirectory/reports" -File) {
    if($file.Name -notmatch '^[A-Za-z0-9_.-]+\.html(?:\.run\.json)?$'){throw 'Unexpected original report file.'}
    Copy-Item -LiteralPath $file.FullName -Destination "$original/reports/"
}
$tar=(Get-Command tar.exe -ErrorAction Stop).Source
$null=Invoke-AtfSetupProcess $tar @('-cf',"$output/original.tar",'-C',$output,'original') $output -TimeoutSeconds 60
$null=Assert-AtfEventuateInfrastructure $config $output -RequiredAvailableMiB 512
$name='atf-j2-eventuate-reconcile-'+[guid]::NewGuid().ToString('N').Substring(0,8)
$program='tar -xf /tmp/runtime.tar -C /tmp && tar -xf /tmp/original.tar -C /tmp && exec java -Xms16m -Xmx128m -Datf.eventuate.live.enabled=true -cp "$(cat /tmp/atf-selection/classpath.txt)" atf.eventuate.live.cleanup.ReconcileOwnedDataCommand /tmp/original /tmp/reconciled'
$null=Invoke-AtfEventuatePodman $config @('create','--name',$name,'--network',$config.network,'--label',"io.atf.owner=$($config.owner)",
    '--label',"io.atf.spec=$($config.spec)",'--memory','384m','--cpus','2','--env','ATF_EVENTUATE_CLEANUP_PASSWORD',
    $config.javaImage,'sh','-c',$program) $output
$null=Invoke-AtfEventuatePodman $config @('cp',"$RuntimeDirectory/runtime.tar","${name}:/tmp/runtime.tar") $output -TimeoutSeconds 60
$null=Invoke-AtfEventuatePodman $config @('cp',"$output/original.tar","${name}:/tmp/original.tar") $output -TimeoutSeconds 60
$native=Invoke-AtfEventuatePodman $config @('start','--attach',$name) $output -TimeoutSeconds 60 -AllowFailure
$container=Get-AtfEventuateContainer $config $name $output
$null=Invoke-AtfEventuatePodman $config @('logs',$name) $output -AllowFailure
$copy=Invoke-AtfEventuatePodman $config @('cp',"${name}:/tmp/reconciled/.",$output) $output -TimeoutSeconds 60 -AllowFailure
@{source='EXPLICIT_OWNED_DATA_RECONCILIATION';container=$name;nativeExit=$container.State.ExitCode;clientExit=$native.ExitCode;
    runtimeArchiveSha256=$capsule.archiveSha256;businessPosts=0;originalNativeVerdict='UNCHANGED'} |
    ConvertTo-Json|Set-Content -LiteralPath "$output/reconciliation-execution.json" -Encoding utf8
Write-Output "ATF_SETUP_RECEIPT=$output"
if($container.State.Running -or $container.State.ExitCode -ne 0 -or $native.ExitCode -ne 0 -or $copy.ExitCode -ne 0){throw 'Reconciliation failed; original evidence and resources preserved.'}
