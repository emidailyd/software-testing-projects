@echo off
cd /d "%~dp0"
call mvn test -Dsurefire.suiteXmlFiles=suite.xml
