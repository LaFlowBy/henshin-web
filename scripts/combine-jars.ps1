# Define the output JAR file
$outputJar = Join-Path -Path (Get-Location) -ChildPath "target\henshin-sdk-1.8.0.jar"

# Create a temporary directory for extracted contents
$subDir = "temp-extracted-contents"
if (Test-Path -Path $subDir) {
    Remove-Item -Path $subDir -Recurse -Force
}
New-Item -ItemType Directory -Path $subDir

Write-Host $subDir

# Get all .jar files in the current directory (non-recursive)
$jarFiles = Get-ChildItem -Path . -Filter *.jar -File

# Change to the temporary directory
Set-Location -Path $subDir

foreach ($jar in $jarFiles) {
    $artifactId = $jar.Name -split '_' | Select-Object -First 1
    $jarPath = "..\" + $jar.Name

    Write-Host "Adding $jarPath as $groupId : $artifactId : $version ..."

    jar -xf $jarPath
}

# Remove all META-INF signature files
Get-ChildItem -Recurse -Path META-INF\* |
    Where-Object { $_.Extension -match '\.(SF|RSA|DSA)' } |
    Remove-Item -Force

$manifestPath = Join-Path $subDir 'META-INF\MANIFEST.MF'
if (Test-Path $manifestPath) {
    $cleaned = Get-Content $manifestPath | Where-Object { $_ -notmatch 'SHA1-Digest|SHA-256-Digest' }
    Set-Content -Path $manifestPath -Value $cleaned
}

# Create the new combined JAR from the extracted contents
Write-Host "Creating combined JAR: $outputJar"
& jar -cf $outputJar *

# Go back to the parent directory
Set-Location -Path ..

# Clean up the temporary directory
Remove-Item -Path $subDir -Recurse -Force

Write-Host "Combined JAR created at $outputJar"