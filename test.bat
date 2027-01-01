@echo off
cd /d "%~dp0"
javac -encoding UTF-8 -d out -sourcepath src tests\ScenarioRunner.java tests\ServiceTest.java || exit /b 1
java -cp out ScenarioRunner tests\scenarios || exit /b 1
java -cp out ServiceTest
