@echo off
rem ============================================================
rem  open-browser.cmd - Wait for the app to come up, then open it
rem  in the default browser. Started in background by run.cmd.
rem  Polls http://localhost:3000/login for up to ~6 minutes
rem  (first run may take minutes while Maven downloads dependencies).
rem ============================================================
set "URL=http://localhost:3000"

for /l %%i in (1,1,180) do (
  curl -s -o nul -w "%%{http_code}" --max-time 2 "%URL%/login" 2>nul | findstr /c:"200" >nul
  if not errorlevel 1 (
    start "" "%URL%"
    exit /b 0
  )
  timeout /t 2 /nobreak >nul
)
rem Timed out: app did not respond. Do nothing (run window shows the error).
exit /b 1
