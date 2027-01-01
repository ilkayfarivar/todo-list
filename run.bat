@echo off
cd /d "%~dp0"
javac -encoding UTF-8 -d out -sourcepath src src\ir\aut\todo\app\Main.java || exit /b 1
java -cp out ir.aut.todo.app.Main
