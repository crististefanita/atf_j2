#Requires -Version 7.4
[CmdletBinding()]
param([string]$ConfigPath="$PSScriptRoot/../config/eventuate-live.json",
      [Parameter(Mandatory)][string]$SourceContainer,[Parameter(Mandatory)][string]$PinnedSourceRepository,[string]$OutputDirectory)
Import-Module "$PSScriptRoot/support/AtfSetup.psm1" -Force
Import-Module "$PSScriptRoot/support/EventuateLab.psm1" -Force
$ErrorActionPreference='Stop'
$output=New-AtfSetupOutput $OutputDirectory
$receipt=[ordered]@{source='RECOVERED_PINNED_UPSTREAM_BUILD';status='RUNNING';resourceMutation='NONE';jars=@()}
$primary=$null
try {
    $config=Read-AtfEventuateConfig $ConfigPath
    if($SourceContainer -notmatch '^atf-j2-eventuate-build-[a-z0-9-]+$'){throw 'Only an explicitly owned completed build is eligible.'}
    $r=Invoke-AtfEventuatePodman $config @('inspect',$SourceContainer) $output
    $container=@($r.Stdout|ConvertFrom-Json -AsHashtable)[0]
    $digest=($config.builderImage -split '@')[1]
    if($container.Config.Labels['io.atf.owner'] -cne $config.owner -or $container.State.Running -or $container.State.ExitCode -ne 0 -or
       ($container.ImageName -notlike "*@${digest}" -and $container.Config.Image -notlike "*@${digest}")) {
        throw 'Completed build owner, image or native outcome differs; no adoption or restart is performed.'
    }
    $git=(Get-Command git -ErrorAction Stop).Source
    $tree=Invoke-AtfSetupProcess $git @('-C',[IO.Path]::GetFullPath($PinnedSourceRepository),'ls-tree','-rz','--full-tree',$config.upstreamCommit) $output
    $expected=@{}
    $textEolOnly=@()
    foreach($row in $tree.Stdout.Split("`0",[StringSplitOptions]::RemoveEmptyEntries)) {
        if($row -notmatch '^([0-9]+) blob ([a-f0-9]{40})\t(.+)$'){throw 'Unexpected pinned Git tree entry.'}
        $expected[$Matches[3]]=$Matches[2]
    }
    if($expected.Count -lt 1){throw 'Empty pinned source tree.'}
    $archive=Join-Path $output 'original-source.tar'
    $null=Invoke-AtfEventuatePodman $config @('cp',"${SourceContainer}:/tmp/source.tar",$archive) $output -TimeoutSeconds 60
    $stream=[IO.File]::OpenRead($archive)
    try {
        $reader=[System.Formats.Tar.TarReader]::new($stream)
        $count=0
        try {
            while($null -ne ($entry=$reader.GetNextEntry())) {
                if($entry.EntryType -in @([System.Formats.Tar.TarEntryType]::Directory,[System.Formats.Tar.TarEntryType]::GlobalExtendedAttributes)){continue}
                if(-not $expected.ContainsKey($entry.Name)){throw "Archive contains an unpinned or duplicate source entry: $($entry.Name)"}
                $hash=[Security.Cryptography.IncrementalHash]::CreateHash([Security.Cryptography.HashAlgorithmName]::SHA1)
                try {
                    if($entry.EntryType -eq [System.Formats.Tar.TarEntryType]::SymbolicLink) {
                        $data=[Text.Encoding]::UTF8.GetBytes($entry.LinkName)
                        $hash.AppendData([Text.Encoding]::UTF8.GetBytes("blob $($data.Length)`0"));$hash.AppendData($data)
                    } elseif($entry.EntryType -in @([System.Formats.Tar.TarEntryType]::RegularFile,[System.Formats.Tar.TarEntryType]::V7RegularFile)) {
                        $hash.AppendData([Text.Encoding]::UTF8.GetBytes("blob $($entry.Length)`0"))
                        $memory=[IO.MemoryStream]::new()
                        try { if($entry.Length -gt 0){$entry.DataStream.CopyTo($memory)};$bytes=$memory.ToArray() } finally {$memory.Dispose()}
                        $hash.AppendData($bytes)
                    } else {throw 'Unsupported source archive entry type.'}
                    $actual=[Convert]::ToHexString($hash.GetHashAndReset()).ToLowerInvariant()
                    if($actual -cne $expected[$entry.Name]) {
                        # Historical Windows text EOL conversion is recorded, never silently normalized.
                        if($entry.EntryType -ne [System.Formats.Tar.TarEntryType]::RegularFile -or $bytes.Contains([byte]0)) {throw "Recovered binary source differs: $($entry.Name)"}
                        $text=[Text.UTF8Encoding]::new($false,$true).GetString($bytes)
                        $canonical=[Text.Encoding]::UTF8.GetBytes($text.Replace("`r`n","`n"))
                        $canonicalHash=[Security.Cryptography.IncrementalHash]::CreateHash([Security.Cryptography.HashAlgorithmName]::SHA1)
                        try {
                            $canonicalHash.AppendData([Text.Encoding]::UTF8.GetBytes("blob $($canonical.Length)`0"));$canonicalHash.AppendData($canonical)
                            $canonicalIdentity=[Convert]::ToHexString($canonicalHash.GetHashAndReset()).ToLowerInvariant()
                        } finally {$canonicalHash.Dispose()}
                        if($canonicalIdentity -cne $expected[$entry.Name]){throw "Recovered source differs beyond text EOL: $($entry.Name)"}
                        $textEolOnly+=$entry.Name
                    }
                } finally {$hash.Dispose()}
                $expected.Remove($entry.Name);$count++
            }
        } finally {$reader.Dispose()}
    } finally {$stream.Dispose()}
    if($expected.Count -ne 0){throw 'Recovered source archive omits pinned files.'}
    foreach($service in @('customer','order')) {
        $file=Join-Path $output "$service.jar"
        $remotePath="/workspace/${service}-service/${service}-service-main/build/libs/${service}-service-main-0.1.0-SNAPSHOT.jar"
        $endpoint=[uri]$config.remote.podman.url
        $uri="http://$($endpoint.Authority)/v1.41/containers/$SourceContainer/archive?path=$([uri]::EscapeDataString($remotePath))"
        $download=Join-Path $output "$service-archive.tar"
        Invoke-WebRequest -Uri $uri -OutFile $download -TimeoutSec 60
        $inputStream=[IO.File]::OpenRead($download)
        try {
            $jarReader=[System.Formats.Tar.TarReader]::new($inputStream);$copied=$false
            try {
                while($null -ne ($entry=$jarReader.GetNextEntry())) {
                    if($entry.EntryType -eq [System.Formats.Tar.TarEntryType]::GlobalExtendedAttributes){continue}
                    if($copied -or [IO.Path]::GetFileName($entry.Name) -cne [IO.Path]::GetFileName($remotePath) -or
                       $entry.EntryType -ne [System.Formats.Tar.TarEntryType]::RegularFile -or $entry.Length -lt 1000000) {throw 'Unexpected application archive entry.'}
                    $destination=[IO.File]::Create($file)
                    try {$entry.DataStream.CopyTo($destination)} finally {$destination.Dispose()}
                    $copied=$true
                }
                if(-not $copied){throw 'Application archive omits the selected JAR.'}
            } finally {$jarReader.Dispose()}
        } finally {$inputStream.Dispose()}
        $receipt.jars+=@{service=$service;file="$service.jar";sha256=(Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash.ToLowerInvariant()}
    }
    $receipt.textEolOnly=$textEolOnly;$receipt.sourceComparison='PINNED_GIT_BLOBS_WITH_EXPLICIT_TEXT_EOL_ONLY'
    $receipt.status='VERIFIED_SOURCE_RECOVERED_BUILD';$receipt.upstreamCommit=$config.upstreamCommit
    $receipt.sourceFiles=$count;$receipt.sourceContainer=$SourceContainer;$receipt.builderImage=$config.builderImage
    $receipt.archiveSha256=(Get-FileHash -LiteralPath $archive -Algorithm SHA256).Hash.ToLowerInvariant()
} catch {$primary=$_.Exception;$receipt.status='FAIL';$receipt.failure=$primary.Message;throw}
finally {Write-AtfEventuateReceipt $receipt (Join-Path $output 'recovered-build.json') $primary;Write-Output "ATF_SETUP_RECEIPT=$output"}
