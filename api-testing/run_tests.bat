@echo off
cd /d "%~dp0"
if not defined GMAIL_ACCESS_TOKEN exit /b 1
if not defined GMAIL_TEST_EMAIL exit /b 1
call newman run GmailTest.postman_collection.json --env-var "access_token=%GMAIL_ACCESS_TOKEN%" --env-var "user_email=%GMAIL_TEST_EMAIL%" -r cli,json --reporter-json-export results.json
