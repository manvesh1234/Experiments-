@echo off
REM Builds MediCoreHMS.jar (requires JDK 11+)
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac --release 11 -encoding UTF-8 -d out @sources.txt || exit /b 1
del sources.txt
echo Main-Class: com.hms.Main> out\manifest.txt
jar cfm MediCoreHMS.jar out\manifest.txt -C out com
echo Built MediCoreHMS.jar  -^>  run with: java -jar MediCoreHMS.jar
