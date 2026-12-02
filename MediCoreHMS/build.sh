#!/usr/bin/env bash
# Builds MediCoreHMS.jar (requires JDK 11+)
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac --release 11 -encoding UTF-8 -d out $(find src -name "*.java")
printf "Main-Class: com.hms.Main\n" > out/manifest.txt
jar cfm MediCoreHMS.jar out/manifest.txt -C out com
echo "Built MediCoreHMS.jar  ->  run with: java -jar MediCoreHMS.jar"
