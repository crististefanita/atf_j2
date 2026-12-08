#Requires -Version 7.4
[CmdletBinding()]
param([string]$ConfigPath="$PSScriptRoot/config/eventuate-live.json",[string]$OutputDirectory)
Import-Module "$PSScriptRoot/scripts/support/AtfSetup.psm1" -Force
Import-Module "$PSScriptRoot/scripts/support/EventuateLab.psm1" -Force
$ErrorActionPreference='Stop'
$output=New-AtfSetupOutput $OutputDirectory
$config=Read-AtfEventuateConfig $ConfigPath
$clock=[Diagnostics.Stopwatch]::StartNew()
$receipt=@{source='READ_ONLY_APPLICATION_READINESS';status='NOT_READY';businessPosts=0;observations=@()}
$primary=$null
try {
    $customer=Get-AtfEventuateContainer $config 'atf-j2-eventuate-customers' $output
    if(-not $customer -or -not $customer.State.Running){throw 'Owned application must already be running.'}
    do {
        $accepted=$true
        foreach($target in @('orders','customers','cdc','leader')) {
            $remaining=[math]::Floor($config.startupSeconds-$clock.Elapsed.TotalSeconds)
            if($remaining -lt 3){throw 'Original application startup budget exhausted.'}
            $url=if($target -eq 'leader'){'http://atf-j2-eventuate-cdc:8080/actuator/metrics/eventuate.cdc.leader'}else{"http://atf-j2-eventuate-${target}:8080/actuator/health"}
            $probe=Invoke-AtfEventuatePodman $config @('exec','atf-j2-eventuate-customers','curl','--connect-timeout','2','--max-time','2','--fail','--silent',$url) $output `
                -TimeoutSeconds ([math]::Min(10,$remaining)) -AllowFailure
            $ready=$false
            if($probe.ExitCode -eq 0) {
                try {$facts=$probe.Stdout|ConvertFrom-Json -AsHashtable
                    $ready=if($target -eq 'leader'){@($facts.measurements).Count -eq 1 -and $facts.measurements[0].value -eq 1}else{$facts.status -ceq 'UP'}
                } catch {$ready=$false}
            }
            $receipt.observations+=@{target=$target;ready=$ready;exitCode=$probe.ExitCode};$accepted=$accepted -and $ready
        }
        if($accepted){$receipt.status='READY';break}
        Start-Sleep -Milliseconds 250
    } while($clock.Elapsed.TotalSeconds -lt $config.startupSeconds)
    if($receipt.status -cne 'READY'){throw 'Application is not ready; no business test admitted.'}
} catch {$primary=$_.Exception;$receipt.failure=$primary.Message;throw}
finally {Write-AtfEventuateReceipt $receipt "$output/application-readiness.json" $primary;Write-Output "ATF_SETUP_RECEIPT=$output"}
