# Steps to deploy to package registry

1. download all `.jar`s of the Henshin SDK
2. add gitlab authentication to your maven `.m2/settings.xml` (Probably in your user folder) like this:

```
<settings>
    <servers>
        <server>
    	    <id>gitlab-maven</id>
            <username>YourUserName</username>
            <password>YourToken</password>
            <configuration>
                <authenticationInfo>
                    <userName>YourUserName</userName>
                    <password>YourToken</password>
                </authenticationInfo>
            </configuration>
        </server>
    </servers>
</settings>
```

3. change version in `install-jars.ps1` variable and `pom.xml`
4. execute `install-jars.ps1`
5. copy the resulting dependecies into `pom.xml`
6. `mvn clean package` and then `mvn deploy`