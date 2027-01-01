#!/bin/sh
cd "$(dirname "$0")"
javac -encoding UTF-8 -d out -sourcepath src src/ir/aut/todo/app/Main.java && java -cp out ir.aut.todo.app.Main
