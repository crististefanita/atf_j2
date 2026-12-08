#Requires -Version 7.4
[CmdletBinding()]
param([ValidateSet('mock-suite','live-approved','live-insufficient','live-unknown','live-suite')][string]$Selection='mock-suite',
      [ValidateSet('EXTENT','FALLBACK')][string]$Renderer='EXTENT',
      [Parameter(Mandatory)][string]$MavenExecutable,[Parameter(Mandatory)][string]$MavenSettings,
      [Parameter(Mandatory)][string]$MavenRepository,[string]$OutputDirectory)
Import-Module "$PSScriptRoot/scripts/support/AtfSetup.psm1" -Force
$ErrorActionPreference='Stop'
$Selection=$Selection.ToLowerInvariant();$Renderer=$Renderer.ToUpperInvariant()
$output=New-AtfSetupOutput $OutputDirectory
$root=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
if(-not $root.StartsWith([IO.Path]::GetFullPath([IO.Path]::GetTempPath()),[StringComparison]::OrdinalIgnoreCase)) {
    throw 'Execute selections only from an owned TMP checkout.'
}
$classes=@{'mock-suite'='atf.eventuate.tests.suites.EventuateComponentSuite';'live-suite'='atf.eventuate.tests.suites.EventuateLiveE2eSuite';
    'live-approved'='atf.eventuate.tests.e2e.EventuateApprovedOrderE2eTest';
    'live-insufficient'='atf.eventuate.tests.e2e.EventuateInsufficientCreditE2eTest';'live-unknown'='atf.eventuate.tests.e2e.EventuateUnknownCustomerE2eTest'}
$revision=(& git --no-optional-locks -C $root rev-parse HEAD).Trim()
if($LASTEXITCODE -ne 0 -or $revision -notmatch '^[a-f0-9]{40}$'){throw 'Actual Git revision required.'}
$files=@(Get-ChildItem -LiteralPath $root -File -Recurse | Where-Object {
    $_.FullName -notmatch '[\\/](?:\.git|target|artifacts|node_modules|\.idea)[\\/]' -and
    $_.FullName -notmatch '[\\/]docs[\\/]testing[\\/]reports[\\/]'
} | Sort-Object FullName | ForEach-Object {
    [ordered]@{path=[IO.Path]::GetRelativePath($root,$_.FullName).Replace('\','/');sha256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant()}
})
$seal=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData([Text.Encoding]::UTF8.GetBytes(($files|ConvertTo-Json -Compress)))).ToLowerInvariant()
$selectionProfile=[ordered]@{schemaVersion=1;selection=$Selection;renderer=$Renderer;mode=if($Selection.StartsWith('live-')){'APPLICATION_E2E'}else{'MOCK_COMPONENT'}}
$profileSeal=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData([Text.Encoding]::UTF8.GetBytes(($selectionProfile|ConvertTo-Json -Compress)))).ToLowerInvariant()
$run=[ordered]@{runId=[guid]::NewGuid().ToString();revision=$revision;sourceSha256=$seal;selection=$classes[$Selection];profileSha256=$profileSeal;renderer=$Renderer}
$run|ConvertTo-Json|Set-Content -LiteralPath (Join-Path $output 'run.json') -Encoding utf8
[IO.File]::WriteAllText((Join-Path $output 'source-inputs.json'),($files|ConvertTo-Json -Depth 12 -Compress))
[IO.File]::WriteAllText((Join-Path $output 'profile.json'),($selectionProfile|ConvertTo-Json -Depth 12 -Compress))
$arguments=@('-B','-ntp','-s',[IO.Path]::GetFullPath($MavenSettings),"-Dmaven.repo.local=$([IO.Path]::GetFullPath($MavenRepository))",'-f',"$root/pom.xml",'-pl','atf-test-eventuate','-am',
    "-Dtest=$($classes[$Selection])",'-Dsurefire.failIfNoSpecifiedTests=false',"-Datf.eventuate.native.directory=$output/native",
    "-Datf.eventuate.report.directory=$output/reports","-Datf.eventuate.report.renderer=$Renderer")
foreach($field in @{'run.id'='runId';'revision'='revision';'source.sha256'='sourceSha256';'selection'='selection';'profile.sha256'='profileSha256'}.GetEnumerator()) {
    $arguments+="-Datf.eventuate.$($field.Key)=$($run[$field.Value])"
}
if($Selection.StartsWith('live-')){$arguments+='-Datf.eventuate.live.enabled=true'}
$arguments+='test'
& $MavenExecutable @arguments *> (Join-Path $output 'maven.log')
$nativeExit=$LASTEXITCODE
$sourceAfter=@(Get-ChildItem -LiteralPath $root -File -Recurse | Where-Object {
    $_.FullName -notmatch '[\\/](?:\.git|target|artifacts|node_modules|\.idea)[\\/]' -and $_.FullName -notmatch '[\\/]docs[\\/]testing[\\/]reports[\\/]'
} | Sort-Object FullName | ForEach-Object {
    [ordered]@{path=[IO.Path]::GetRelativePath($root,$_.FullName).Replace('\','/');sha256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant()}
})
$stable=($seal -ceq [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData([Text.Encoding]::UTF8.GetBytes(($sourceAfter|ConvertTo-Json -Compress)))).ToLowerInvariant())
[ordered]@{runId=$run.runId;exitCode=$nativeExit;sourceStable=$stable;logAvailable=$true;log='maven.log';logSha256=(Get-FileHash -LiteralPath (Join-Path $output 'maven.log') -Algorithm SHA256).Hash.ToLowerInvariant()} |
    ConvertTo-Json | Set-Content -LiteralPath (Join-Path $output 'execution.json') -Encoding utf8
Write-Output "ATF_EVENTUATE_RUN=$output"
if(-not $stable){throw 'Source changed during native execution; publication refused.'}
exit $nativeExit
