# Poker
- Silly black jack game
- JDK 17 + required

## Tests
### For tests install:
```powershell
curl.exe -O https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.2/junit-platform-console-standalone-1.10.2.jar
```
in lib folder
### Run with:
1.
```powershell
javac -cp lib\junit-platform-console-standalone-1.10.2.jar -d out *.java
```
if above doesnt work
```powershell
javac -encoding UTF-8 -cp lib\junit-platform-console-standalone-1.10.2.jar -d out *.java
```
2.
```powershell
java -jar lib\junit-platform-console-standalone-1.10.2.jar execute --class-path out --scan-class-path
```