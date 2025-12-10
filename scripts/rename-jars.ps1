$libsPath = "temp"
$version = "1.8.0"  

# Loop through all JAR files in the libs folder
Get-ChildItem -Path $libsPath -Filter *.jar | ForEach-Object {
    $artifactId = $_.FullName -split '_' | Select-Object -First 1
    $artifactId = ($_.Name -split '_')[0]
    $newName = "{0}-{1}.jar" -f $artifactId, $version
    $newPath = Join-Path -Path $libsPath -ChildPath $newName
    Rename-Item -Path $_.FullName -NewName $newName
    Write-Host "Renamed to: $newPath"
}