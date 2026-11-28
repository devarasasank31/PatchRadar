@echo off
pushd "C:\Users\satya\Documents\Default Project\PatchRadar"
C:\Users\satya\.m2\wrapper\dists\apache-maven-3.9.11\d6d3cbd4012d4c1d840e93277aca316c\bin\mvn.cmd -f "C:\Users\satya\Documents\Default Project\PatchRadar\backend\pom.xml" -B compile
popd
echo ERRORLEVEL=%errorlevel%