$ErrorActionPreference = "Stop"
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$mavenVersion = "3.9.6"
$mavenRoot = Join-Path $scriptDir ".mvn\apache-maven-$mavenVersion"
$mavenBin = Join-Path $mavenRoot "bin\mvn.cmd"
$jdkRoot = Join-Path $scriptDir ".mvn\jdk8"

if (!(Test-Path $mavenBin)) {
    $zipPath = Join-Path $scriptDir ".mvn\apache-maven-$mavenVersion-bin.zip"
    $url = "https://archive.apache.org/dist/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip"
    Write-Host "Downloading Maven $mavenVersion..."
    Invoke-WebRequest -Uri $url -OutFile $zipPath
    Expand-Archive -Path $zipPath -DestinationPath (Join-Path $scriptDir ".mvn") -Force
    Remove-Item $zipPath
}

if (!(Get-Command javac -ErrorAction SilentlyContinue)) {
    $javac = Get-ChildItem $jdkRoot -Recurse -Filter javac.exe -ErrorAction SilentlyContinue | Select-Object -First 1
    if (!$javac) {
        $zipPath = Join-Path $scriptDir ".mvn\jdk8.zip"
        $url = "https://api.adoptium.net/v3/binary/latest/8/ga/windows/x64/jdk/hotspot/normal/eclipse"
        Write-Host "Downloading JDK 8..."
        Invoke-WebRequest -Uri $url -OutFile $zipPath
        New-Item -ItemType Directory -Force -Path $jdkRoot | Out-Null
        tar -xf $zipPath -C $jdkRoot
        Remove-Item $zipPath
        $javac = Get-ChildItem $jdkRoot -Recurse -Filter javac.exe | Select-Object -First 1
    }
    $env:JAVA_HOME = Split-Path -Parent (Split-Path -Parent $javac.FullName)
    $env:PATH = (Join-Path $env:JAVA_HOME "bin") + ";" + $env:PATH
}

& $mavenBin @args
exit $LASTEXITCODE
