#Requires -Version 7.4
[CmdletBinding()]
param([Parameter(Mandatory)][string]$MavenHome,[Parameter(Mandatory)][string]$MavenRepository,
      [Parameter(Mandatory)][string]$SurefireXml,[string]$OutputDirectory)
Import-Module "$PSScriptRoot/scripts/support/AtfSetup.psm1" -Force
Import-Module "$PSScriptRoot/scripts/support/EventuateRuns.psm1" -Force
$ErrorActionPreference='Stop'
$output=New-AtfSetupOutput $OutputDirectory
$root=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
if(-not $root.StartsWith([IO.Path]::GetFullPath([IO.Path]::GetTempPath()),[StringComparison]::OrdinalIgnoreCase)){throw 'Use an owned TMP checkout.'}
$runtime=Join-Path $output 'atf-selection'
$null=New-Item -ItemType Directory -Path "$runtime/project","$runtime/results" -Force
$source=@(Get-AtfEventuateSourceInputs $root)
foreach($name in @('pom.xml','.mvn','lib','config')) {Copy-Item -LiteralPath (Join-Path $root $name) -Destination "$runtime/project/" -Recurse}
foreach($module in @('atf-sql','atf-validation','atf-test-eventuate')) {
    $null=New-Item -ItemType Directory -Path "$runtime/project/$module/target" -Force
    Copy-Item -LiteralPath "$root/$module/pom.xml" -Destination "$runtime/project/$module/"
    foreach($kind in @('classes','test-classes')) {
        if(Test-Path -LiteralPath "$root/$module/target/$kind"){Copy-Item -LiteralPath "$root/$module/target/$kind" -Destination "$runtime/project/$module/target/" -Recurse}
    }
}
Copy-Item -LiteralPath $MavenHome -Destination "$runtime/maven" -Recurse
Copy-Item -LiteralPath $MavenRepository -Destination "$runtime/m2" -Recurse
$settings='<settings><profiles><profile><id>cache</id><repositories><repository><id>existing-cache</id><url>file:///tmp/atf-selection/m2</url></repository></repositories><pluginRepositories><pluginRepository><id>existing-cache</id><url>file:///tmp/atf-selection/m2</url></pluginRepository></pluginRepositories></profile></profiles><activeProfiles><activeProfile>cache</activeProfile></activeProfiles></settings>'
[IO.File]::WriteAllText("$runtime/settings.xml",$settings)
$xmlSettings=[Xml.XmlReaderSettings]::new();$xmlSettings.DtdProcessing=[Xml.DtdProcessing]::Prohibit;$xmlSettings.XmlResolver=$null
$reader=[Xml.XmlReader]::Create([IO.Path]::GetFullPath($SurefireXml),$xmlSettings)
try {$document=[Xml.XmlDocument]::new();$document.XmlResolver=$null;$document.Load($reader)} finally {$reader.Dispose()}
$properties=$document.SelectNodes('/testsuite/properties/property[@name="surefire.test.class.path"]')
if($properties.Count -ne 1){throw 'One original Surefire classpath property required.'}
$entries=$properties[0].GetAttribute('value').Split([IO.Path]::PathSeparator,[StringSplitOptions]::None)
if($entries[-1] -ceq ''){$entries=@($entries|Select-Object -SkipLast 1)}
if($entries.Count -lt 3 -or $entries -contains ''){throw 'Implicit working-directory classpath entry refused.'}
$classpath=@(foreach($entry in $entries) {
    $file=[IO.Path]::GetFullPath($entry)
    $cache=[IO.Path]::GetFullPath($MavenRepository)
    if($file.StartsWith($cache+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)) {
        '/tmp/atf-selection/m2/'+[IO.Path]::GetRelativePath($cache,$file).Replace('\','/')
    } elseif($file.StartsWith($root+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)) {
        $relative=[IO.Path]::GetRelativePath($root,$file).Replace('\','/').TrimEnd('/')
        $classDirectory=$relative -match '^(atf-sql|atf-validation|atf-test-eventuate)/target/(classes|test-classes)$'
        $reactorJar=$relative -match '^(?<module>atf-sql|atf-validation)/target/\k<module>-[A-Za-z0-9._-]+\.jar$'
        if(-not $classDirectory -and -not $reactorJar){throw "Unreviewed project classpath entry: $relative"}
        if($reactorJar){Copy-Item -LiteralPath $file -Destination "$runtime/project/$relative"}
        '/tmp/atf-selection/project/'+$relative
    } else {throw 'Original classpath escapes the qualified project/cache.'}
})
if($classpath.Count -lt 3){throw 'Original runtime classpath is incomplete.'}
[IO.File]::WriteAllText("$runtime/classpath.txt",($classpath -join ':'))
$inputs=@(Get-ChildItem -LiteralPath $runtime -File -Recurse | Sort-Object FullName | ForEach-Object {
    @{path=[IO.Path]::GetRelativePath($runtime,$_.FullName).Replace('\','/');sha256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant()}
})
$sourceAfter=@(Get-AtfEventuateSourceInputs $root)
if((Get-AtfEventuateSeal $source) -cne (Get-AtfEventuateSeal $sourceAfter)){throw 'Authored inputs changed during runtime export.'}
$manifest=@{schemaVersion=1;sourceSha256=(Get-AtfEventuateSeal $source);inputs=$inputs}
$manifest|ConvertTo-Json -Depth 12|Set-Content -LiteralPath "$output/runtime-manifest.json" -Encoding utf8
$source|ConvertTo-Json -Depth 4|Set-Content -LiteralPath "$output/source-inputs.json" -Encoding utf8
$tar=(Get-Command tar.exe -ErrorAction Stop).Source
$null=Invoke-AtfSetupProcess $tar @('-cf',"$output/runtime.tar",'-C',$output,'atf-selection') $output -TimeoutSeconds 60
foreach($entry in $inputs) {
    if((Get-FileHash -LiteralPath "$runtime/$($entry.path)" -Algorithm SHA256).Hash.ToLowerInvariant() -cne $entry.sha256){throw 'Runtime changed while sealing archive.'}
}
@{schemaVersion=1;sourceSha256=$manifest.sourceSha256;
    manifestSha256=(Get-FileHash -LiteralPath "$output/runtime-manifest.json" -Algorithm SHA256).Hash.ToLowerInvariant();
    archiveSha256=(Get-FileHash -LiteralPath "$output/runtime.tar" -Algorithm SHA256).Hash.ToLowerInvariant()} |
    ConvertTo-Json|Set-Content -LiteralPath "$output/capsule.json" -Encoding utf8
Write-Output "ATF_EVENTUATE_RUNTIME=$output"
