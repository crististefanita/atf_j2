#Requires -Version 7.4
[CmdletBinding()]
param([ValidateSet('mock-suite','live-approved','live-insufficient','live-unknown','live-suite')][string]$Selection='live-approved',
      [ValidateSet('EXTENT','FALLBACK')][string]$Renderer='EXTENT',
      [Parameter(Mandatory)][string]$RuntimeDirectory,[string]$ConfigPath="$PSScriptRoot/config/eventuate-live.json",[string]$OutputDirectory,
      [ValidateSet('none','orders-unavailable','after-witness')][string]$Probe='none')
Import-Module "$PSScriptRoot/scripts/support/AtfSetup.psm1" -Force
Import-Module "$PSScriptRoot/scripts/support/EventuateLab.psm1" -Force
Import-Module "$PSScriptRoot/scripts/support/EventuateRuns.psm1" -Force
$ErrorActionPreference='Stop'
$Selection=$Selection.ToLowerInvariant();$Renderer=$Renderer.ToUpperInvariant();$Probe=$Probe.ToLowerInvariant()
if($Selection.StartsWith('live-')){Assert-AtfEventuateCleanupPassword}
$output=New-AtfSetupOutput $OutputDirectory
$root=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$config=Read-AtfEventuateConfig $ConfigPath
$manifest=Get-Content -LiteralPath "$RuntimeDirectory/runtime-manifest.json" -Raw|ConvertFrom-Json -AsHashtable
$capsule=Get-Content -LiteralPath "$RuntimeDirectory/capsule.json" -Raw|ConvertFrom-Json -AsHashtable
if($capsule.schemaVersion -ne 1 -or $capsule.sourceSha256 -cne $manifest.sourceSha256 -or
   (Get-FileHash -LiteralPath "$RuntimeDirectory/runtime-manifest.json" -Algorithm SHA256).Hash.ToLowerInvariant() -cne $capsule.manifestSha256 -or
   (Get-FileHash -LiteralPath "$RuntimeDirectory/runtime.tar" -Algorithm SHA256).Hash.ToLowerInvariant() -cne $capsule.archiveSha256){throw 'Sealed runtime capsule changed.'}
$source=@(Get-AtfEventuateSourceInputs $root)
if((Get-AtfEventuateSeal $source) -cne $manifest.sourceSha256){throw 'Source changed after compiled runtime export; rebuild and export again.'}
$revision=(& git --no-optional-locks -C $root rev-parse HEAD).Trim()
if($LASTEXITCODE -ne 0 -or $revision -notmatch '^[a-f0-9]{40}$'){throw 'Actual source revision required.'}
$selectionProfile=@{schemaVersion=1;selection=$Selection;renderer=$Renderer;probe=$Probe;mode=if($Probe -ne 'none'){'CONTROLLED_REAL_LAB_NEGATIVE'}elseif($Selection.StartsWith('live-')){'APPLICATION_E2E'}else{'MOCK_COMPONENT'};
    labSpec=$config.spec;runBudgetMs=15000;readTimeoutMs=2000;runtimeSeal=$capsule.archiveSha256}
$run=@{runId=[guid]::NewGuid().ToString();revision=$revision;sourceSha256=$manifest.sourceSha256;selection=(Get-AtfEventuateSelection $Selection);profileSha256=(Get-AtfEventuateSeal $selectionProfile);renderer=$Renderer}
$run|ConvertTo-Json|Set-Content -LiteralPath "$output/run.json" -Encoding utf8
[IO.File]::WriteAllText("$output/source-inputs.json",($source|ConvertTo-Json -Depth 12 -Compress))
[IO.File]::WriteAllText("$output/profile.json",($selectionProfile|ConvertTo-Json -Depth 12 -Compress))
$name='atf-j2-eventuate-selection-'+$run.runId.Substring(0,8)
$result='/tmp/atf-selection/results'
$nativeArguments=@('-o','-B','-ntp','-s','/tmp/atf-selection/settings.xml','-Dmaven.repo.local=/tmp/atf-selection/m2','-f','/tmp/atf-selection/project/atf-test-eventuate/pom.xml',
    "-Dtest=$($run.selection)",'-Datf.test.heap.max=192m',"-Datf.eventuate.native.directory=$result/native", "-Datf.eventuate.report.directory=$result/reports","-Datf.eventuate.report.renderer=$Renderer")
foreach($field in @{'run.id'='runId';'revision'='revision';'source.sha256'='sourceSha256';'selection'='selection';'profile.sha256'='profileSha256'}.GetEnumerator()){$nativeArguments+="-Datf.eventuate.$($field.Key)=$($run[$field.Value])"}
if($Selection.StartsWith('live-')){$nativeArguments+='-Datf.eventuate.live.enabled=true'}
if($Probe -eq 'orders-unavailable'){$nativeArguments+='-Datf.eventuate.live.orders=http://127.0.0.1:1'}
if($Probe -eq 'after-witness'){$nativeArguments+='-Datf.eventuate.live.failure=after-witness'}
$nativeArguments+='org.apache.maven.plugins:maven-surefire-plugin:3.5.2:test'
if($nativeArguments|Where-Object {$_ -notmatch '^[A-Za-z0-9_./:=,+-]+$'}){throw 'Unsafe native Maven argument.'}
$program='tar -xf /tmp/runtime.tar -C /tmp && cd /tmp/atf-selection/project/atf-test-eventuate && exec sh /tmp/atf-selection/maven/bin/mvn '+($nativeArguments -join ' ')
$primary=$null
try {
    $null=Assert-AtfEventuateInfrastructure $config $output -RequiredAvailableMiB 768
    $create=@('create','--name',$name,'--network',$config.network,'--label',"io.atf.owner=$($config.owner)",'--label',"io.atf.spec=$($config.spec)",
        '--label',"io.atf.run=$($run.runId)",'--memory','640m','--cpus','2','--env','MAVEN_OPTS=-Xms32m -Xmx128m')
    if($Selection.StartsWith('live-')){$create+=@('--env','ATF_EVENTUATE_CLEANUP_PASSWORD')}
    $create+=@($config.javaImage,'sh','-c',$program)
    $null=Invoke-AtfEventuatePodman $config $create $output
    $archiveSeal=(Get-FileHash -LiteralPath "$RuntimeDirectory/runtime.tar" -Algorithm SHA256).Hash.ToLowerInvariant()
    if($archiveSeal -cne $capsule.archiveSha256){throw 'Transferred capsule identity changed.'}
    $null=Invoke-AtfEventuatePodman $config @('cp',"$RuntimeDirectory/runtime.tar","${name}:/tmp/runtime.tar") $output -TimeoutSeconds 60
    $execution=Invoke-AtfEventuatePodman $config @('start','--attach',$name) $output -TimeoutSeconds 240 -AllowFailure
    $container=Get-AtfEventuateContainer $config $name $output
    if($container.Config.Labels['io.atf.run'] -cne $run.runId){throw 'Native runner identity changed.'}
    $nativeLog=Invoke-AtfEventuatePodman $config @('logs',$name) $output -TimeoutSeconds 30 -AllowFailure
    [IO.File]::WriteAllText("$output/maven.log",$nativeLog.Stdout+"`n"+$nativeLog.Stderr)
    $receipt=@{runId=$run.runId;exitCode=$container.State.ExitCode;clientExitCode=$execution.ExitCode;stillRunning=$container.State.Running;
        container=$name;runtimeArchiveSha256=$archiveSeal;javaImage=$config.javaImage;sourceStable=$true;logAvailable=($nativeLog.ExitCode -eq 0);
        log='maven.log';logSha256=(Get-FileHash "$output/maven.log").Hash.ToLowerInvariant()}
    if($container.State.Running -or $execution.ExitCode -eq 124){$receipt.exitCode=124}
    $receipt|ConvertTo-Json|Set-Content -LiteralPath "$output/execution.json" -Encoding utf8
    $null=Invoke-AtfEventuatePodman $config @('cp',"${name}:$result/.",$output) $output -TimeoutSeconds 60 -AllowFailure
    if((Get-AtfEventuateSeal @(Get-AtfEventuateSourceInputs $root)) -cne $manifest.sourceSha256){
        $receipt.sourceStable=$false;$receipt|ConvertTo-Json|Set-Content -LiteralPath "$output/execution.json" -Encoding utf8
        throw 'Authored inputs drifted during execution; publication refused.'
    }
    if($receipt.exitCode -ne 0 -or $execution.ExitCode -ne 0){throw 'Native selection failed; original evidence retained.'}
} catch {$primary=$_.Exception;throw}
finally {Write-Output "ATF_EVENTUATE_RUN=$output"}
