#Requires -Version 7.4
[CmdletBinding()]
param([string]$ConfigPath="$PSScriptRoot/../config/eventuate-live.json",[string]$OutputDirectory)
Import-Module "$PSScriptRoot/support/AtfSetup.psm1" -Force
Import-Module "$PSScriptRoot/support/EventuateLab.psm1" -Force
$ErrorActionPreference='Stop'
$output=New-AtfSetupOutput $OutputDirectory
$receipt=[ordered]@{source='OWNED_EVENTUATE_CLEANUP_AUTHORITY';status='RUNNING';businessRowsModified=0}
$primary=$null
try {
    Assert-AtfEventuateCleanupPassword
    $config=Read-AtfEventuateConfig $ConfigPath
    $container=Get-AtfEventuateContainer $config 'atf-j2-eventuate-db' $output
    if(-not $container -or -not $container.State.Running){throw 'Reviewed owned application database must be running.'}
    $file=Join-Path (Split-Path -Parent $ConfigPath) 'eventuate-cleanup.sql'
    $receipt.sqlSha256=(Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash.ToLowerInvariant()
    $null=Invoke-AtfEventuatePodman $config @('cp',$file,'atf-j2-eventuate-db:/tmp/atf-cleanup.sql') $output
    $program=@'
set -eu
printf '%s\n'   "CREATE USER IF NOT EXISTS 'atf_cleanup'@'%' IDENTIFIED BY '$ATF_EVENTUATE_CLEANUP_PASSWORD';"   "ALTER USER 'atf_cleanup'@'%' IDENTIFIED BY '$ATF_EVENTUATE_CLEANUP_PASSWORD';"   'source /tmp/atf-cleanup.sql' | mysql --user=root --password=atf-lab-admin
'@
    $program=$program.Replace("`r",'')
    $null=Invoke-AtfEventuatePodman $config @('exec','--env','ATF_EVENTUATE_CLEANUP_PASSWORD',
        'atf-j2-eventuate-db','sh','-c',$program) $output
    $receipt.status='PASS'
} catch {$primary=$_.Exception;$receipt.status='FAIL';$receipt.failure=$primary.Message;throw}
finally {Write-AtfEventuateReceipt $receipt (Join-Path $output 'cleanup-authority.json') $primary;Write-Output "ATF_SETUP_RECEIPT=$output"}
