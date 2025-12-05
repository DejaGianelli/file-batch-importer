## Flat File Importer

Sample batch application that process a flat text file of addresses and import it into database

- Spring (Data JPA + Web + Batch)
- Picocli

### CLI Tool

A simple development CLI utility to generate a huge file with random addresses.

#### Compiling

From root dir:

```powershell
(
  mvn compile
) -and (
  mvn dependency:build-classpath "-Dmdep.outputFile=classpath.txt"
) -and (
  Add-Content -Path classpath.txt -Value ";target\classes;cli-out" -NoNewline
)
```

```powershell
javac -cp (Get-Content classpath.txt) -d cli-out "tool/cli/*.java"
```

#### Commands:

Feed address table
```powershell
java -cp (Get-Content classpath.txt) cli.BatchImporter dbfeed -f addresses.csv -s 1000 -r 1000000
```