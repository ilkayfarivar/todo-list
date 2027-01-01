#!/bin/sh
cd "$(dirname "$0")"
javac -encoding UTF-8 -d out -sourcepath src tests/ScenarioRunner.java tests/ServiceTest.java &&
java -cp out ScenarioRunner tests/scenarios &&
java -cp out ServiceTest
