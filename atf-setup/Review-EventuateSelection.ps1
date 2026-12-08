#Requires -Version 7.4
[CmdletBinding()]
param(
    [Parameter(Mandatory)][ValidateSet('mock-suite','live-approved','live-insufficient','live-unknown','live-suite')][string]$Selection,
    [Parameter(Mandatory)][string]$RuntimeDirectory,
    [Parameter(Mandatory)][string]$OriginalRunDirectory,
    [string]$PublicDirectory
)
$ErrorActionPreference = 'Stop'
$runtime = (Resolve-Path -LiteralPath (Join-Path $RuntimeDirectory 'atf-selection')).Path
$manifest = Get-Content -LiteralPath (Join-Path $RuntimeDirectory 'runtime-manifest.json') -Raw | ConvertFrom-Json -AsHashtable
$capsule = Get-Content -LiteralPath (Join-Path $RuntimeDirectory 'capsule.json') -Raw | ConvertFrom-Json -AsHashtable
if ((Get-FileHash -LiteralPath (Join-Path $RuntimeDirectory 'runtime-manifest.json')).Hash.ToLowerInvariant() -cne $capsule.manifestSha256) {
    throw 'Runtime manifest differs from the sealed capsule.'
}
$run = Get-Content -LiteralPath (Join-Path $OriginalRunDirectory 'run.json') -Raw | ConvertFrom-Json -AsHashtable
$profile = Get-Content -LiteralPath (Join-Path $OriginalRunDirectory 'profile.json') -Raw | ConvertFrom-Json -AsHashtable
if ($run.sourceSha256 -cne $capsule.sourceSha256 -or $profile.runtimeSeal -cne $capsule.archiveSha256) {
    throw 'Review runtime differs from the original selection.'
}
$inputs = [Collections.Generic.Dictionary[string,string]]::new([StringComparer]::Ordinal)
foreach ($entry in $manifest.inputs) {
    if ($entry.path -eq 'classpath.txt' -or $entry.path -match '^(project/[^/]+/target/|m2/).+\.(jar|class)$') {
        $inputs.Add($entry.path, $entry.sha256)
    }
}
foreach ($entry in $inputs.GetEnumerator()) {
    if ($entry.Key -notmatch '^[A-Za-z0-9._+/$-]+$' -or $entry.Key.Split('/') -contains '..' -or
        (Get-FileHash -LiteralPath (Join-Path $runtime $entry.Key)).Hash.ToLowerInvariant() -cne $entry.Value) {
        throw 'A compiled review input differs from its manifest.'
    }
}
$prefix = '/tmp/atf-selection/'
$classpath = @(foreach ($entry in ([IO.File]::ReadAllText((Join-Path $runtime 'classpath.txt')).Split(':'))) {
    if (!$entry.StartsWith($prefix, [StringComparison]::Ordinal)) { throw 'Unexpected runtime classpath root.' }
    $relative = $entry.Substring($prefix.Length)
    if ($relative -notmatch '^(project/[^/]+/target/|m2/)[A-Za-z0-9._+/-]+$' -or $relative.Split('/') -contains '..') {
        throw 'Unexpected runtime classpath entry.'
    }
    Join-Path $runtime $relative
})
$java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java' } else { (Get-Command java -CommandType Application).Source }
$destination = if ($PublicDirectory) { [IO.Path]::GetFullPath($PublicDirectory) } else { '-' }
& $java '-Xmx256m' '-Djava.awt.headless=true' '-cp' ($classpath -join [IO.Path]::PathSeparator) `
    'atf.eventuate.tests.support.publication.EventuatePublicationCommand' $Selection $OriginalRunDirectory $destination
exit $LASTEXITCODE
