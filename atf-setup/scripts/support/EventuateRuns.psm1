#Requires -Version 7.4
Set-StrictMode -Version Latest
$ErrorActionPreference='Stop'
function Get-AtfEventuateSourceInputs {
    param([Parameter(Mandatory)][string]$Root)
    @(Get-ChildItem -LiteralPath $Root -File -Recurse | Where-Object {
        $_.FullName -notmatch '[\\/](?:\.git|target|artifacts|node_modules|\.idea)[\\/]' -and
        $_.FullName -notmatch '[\\/]docs[\\/]testing[\\/]reports[\\/]'
    } | Sort-Object FullName | ForEach-Object {
        [ordered]@{path=[IO.Path]::GetRelativePath($Root,$_.FullName).Replace('\','/');sha256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant()}
    })
}
function Get-AtfEventuateSeal {
    param([Parameter(Mandatory)]$Value)
    [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData([Text.Encoding]::UTF8.GetBytes(($Value|ConvertTo-Json -Depth 12 -Compress)))).ToLowerInvariant()
}
function Get-AtfEventuateSelection {
    param([Parameter(Mandatory)][string]$Selection)
    $classes=@{'mock-suite'='atf.eventuate.tests.suites.EventuateComponentSuite';'live-suite'='atf.eventuate.tests.suites.EventuateLiveE2eSuite';
        'live-approved'='atf.eventuate.tests.e2e.EventuateApprovedOrderE2eTest';
        'live-insufficient'='atf.eventuate.tests.e2e.EventuateInsufficientCreditE2eTest';'live-unknown'='atf.eventuate.tests.e2e.EventuateUnknownCustomerE2eTest'}
    if(-not $classes.ContainsKey($Selection)){throw 'Unknown native Eventuate selection.'}
    $classes[$Selection]
}
Export-ModuleMember -Function Get-AtfEventuateSourceInputs,Get-AtfEventuateSeal,Get-AtfEventuateSelection
