@echo off
rem Compiles sources and tests into out\
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac --release 17 -Xlint:all -encoding UTF-8 -cp lib\algs4.jar -d out src\smartcity\core\*.java src\smartcity\model\*.java src\smartcity\route\*.java src\smartcity\io\*.java src\smartcity\tools\*.java src\smartcity\app\*.java test\smartcity\*.java
