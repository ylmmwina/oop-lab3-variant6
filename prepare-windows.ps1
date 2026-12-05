# Downloads the official Gradle Wrapper JAR with its checksum verified.
# Required once because this distributable archive intentionally omits the binary JAR.
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$destination = Join-Path $PSScriptRoot 'gradle\wrapper\gradle-wrapper.jar'
$expected = '81a82aaea5abcc8ff68b3dfcb58b3c3c429378efd98e7433460610fecd7ae45f'
$actual = if (Test-Path $destination) { (Get-FileHash -Algorithm SHA256 $destination).Hash.ToLowerInvariant() } else { '' }
if ($actual -eq $expected) {
    Write-Host 'Gradle Wrapper: already present and verified.' -ForegroundColor Green
    exit 0
}
if (Test-Path $destination) { Remove-Item $destination -Force }
Write-Host 'Downloading official Gradle 8.13 Wrapper JAR...'
try {
    Invoke-WebRequest -Uri 'https://raw.githubusercontent.com/gradle/gradle/v8.13.0/gradle/wrapper/gradle-wrapper.jar' -OutFile $destination -UseBasicParsing
    $actual = (Get-FileHash -Algorithm SHA256 $destination).Hash.ToLowerInvariant()
    if ($actual -ne $expected) {
        Remove-Item $destination -Force
        throw "Checksum verification failed. Got $actual"
    }
    Write-Host 'Gradle Wrapper downloaded and verified.' -ForegroundColor Green
} catch {
    Write-Host 'Gradle Wrapper download failed. Check the URL, network access, or proxy settings.' -ForegroundColor Red
    throw
}
