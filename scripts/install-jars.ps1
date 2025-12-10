$gitlabHost = "https://gitlab.uni-marburg.de"
$projectId = "3565"
$groupId = "org.eclipse.emf.henshin" 
$artifactBaseName = "org.eclipse.emf.henshin"
$version = "1.8.0"  
$libsPath = "libs"
$mavenRepoUrl = "$gitlabHost/api/v4/projects/$projectId/packages/maven"
$repoId = "gitlab-maven"
# Initialize a list to store Maven dependencies
$mavenDependencies = ""

# Loop through all JAR files in the libs folder
Get-ChildItem -Path $libsPath -Filter *.jar | ForEach-Object {
    $artifactId = $_.BaseName -split '-' | Select-Object -First 1
    $jarFile = $_
    $pomContent = @"
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
                             http://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>$groupId</groupId>
  <artifactId>$artifactId</artifactId>
  <version>$version</version>
  <packaging>jar</packaging>

  <repositories>
    <repository>
      <id>$repoId</id>
      <url>$mavenRepoUrl</url>
    </repository>
  </repositories>
  <distributionManagement>
    <repository>
      <id>$repoId</id>
      <url>$mavenRepoUrl</url>
    </repository>
    <snapshotRepository>
      <id>$repoId</id>
      <url>$mavenRepoUrl</url>
    </snapshotRepository>
  </distributionManagement>
</project>
"@

    $tempDir = New-Item -ItemType Directory -Path (Join-Path -Path (Get-Location) -ChildPath ("maven-" + [System.Guid]::NewGuid().ToString()))
    $pomPath = Join-Path $tempDir.FullName "pom.xml"
    $tempJar = Join-Path $tempDir.FullName $jarFile.Name
    # $targetFolder = Join-Path -Path $tempDir.FullName -ChildPath "target"
    # if (-not (Test-Path -Path $targetFolder)) {
    #   New-Item -ItemType Directory -Path $targetFolder | Out-Null
    # }

    $pomContent | Set-Content $pomPath -Encoding UTF8
    Copy-Item $jarFile.FullName $tempJar

    mvn deploy:deploy-file `
      -Dfile="$tempJar" `
      -DpomFile="$pomPath" `
      -Durl="$mavenRepoUrl" `
      -DrepositoryId="$repoId" `
      -s "$env:USERPROFILE\.m2\settings.xml" `
    # Set-Location -Path ..

    $dependency = "      <dependency>`n        <groupId>$groupId</groupId>`n        <artifactId>$artifactId</artifactId>`n        <version>$version</version>`n      </dependency>`n"

    $mavenDependencies += $dependency

    Remove-Item -Recurse -Force $tempDir
}

# Print all Maven dependencies at the end
Write-Host "Generated Maven Dependencies:"
$mavenDependencies | ForEach-Object { Write-Host $_ }

# Deploy BOM Package

$bomPom = @"
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
                             http://maven.apache.org/xsd/maven-4.0.0.xsd">

  <modelVersion>4.0.0</modelVersion>

  <groupId>org.eclipse.emf.henshin</groupId>
  <artifactId>henshin-sdk</artifactId>
  <version>1.8.0</version>
  <packaging>jar</packaging>
  <name>Henshin SDK</name>
  <description>Henshin SDK compiled as a standalone JAR for integration</description>
  <url>https://github.com/eclipse-henshin/henshin</url>

  <licenses>
    <license>
      <name>Eclipse Public License 2.0</name>
      <url>https://www.eclipse.org/legal/epl-2.0/</url>
      <distribution>repo</distribution>
    </license>
  </licenses>

  <dependencies>
$mavenDependencies  </dependencies>

  <repositories>
    <repository>
      <id>gitlab-maven</id>
      <url>https://gitlab.uni-marburg.de/api/v4/projects/3565/packages/maven</url>
    </repository>
  </repositories>
  <distributionManagement>
    <repository>
      <id>gitlab-maven</id>
      <url>https://gitlab.uni-marburg.de/api/v4/projects/3565/packages/maven</url>
    </repository>
    <snapshotRepository>
      <id>gitlab-maven</id>
      <url>https://gitlab.uni-marburg.de/api/v4/projects/3565/packages/maven</url>
    </snapshotRepository>
  </distributionManagement>

  <!-- <build>
    <plugins>
      <plugin>
        <groupId>org.codehaus.mojo</groupId>
        <artifactId>exec-maven-plugin</artifactId>
        <version>3.0.0</version>
        <executions>
          <execution>
            <phase>package</phase>
            <goals>
              <goal>exec</goal>
            </goals>
            <configuration>
              <executable>powershell</executable>
              <arguments>
                <argument>-NoProfile</argument>
                <argument>-ExecutionPolicy</argument>
                <argument>Bypass</argument>
                <argument>-File</argument>
                <argument>${project.basedir}/combine-jars.ps1</argument>
              </arguments>
            </configuration>
          </execution>
        </executions>
      </plugin>
    </plugins>
  </build> -->
</project>
"@

$bomPom | Set-Content -Path (Join-Path -Path (Get-Location) -ChildPath "pom.xml") -Encoding UTF8

mvn deploy
