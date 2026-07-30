@echo off
setlocal
rem ============================================================
rem  run.cmd - One-click build & run for Bridge Management System
rem  Requires: JDK 17+ on PATH, SQL Server with BridgeInspectionDB
rem  (first time on a new PC: run restore-db.cmd to restore the DB)
rem ============================================================
call setup-wrapper.cmd
if errorlevel 1 exit /b 1

call mvnw.cmd -q dependency:copy "-Dartifact=com.microsoft.sqlserver:mssql-jdbc_auth:12.6.1.x64:dll" "-DoutputDirectory=target\native"
if errorlevel 1 exit /b 1

rem The flags below silence native-access warnings and are only valid on
rem JDK 24+. Detect the Java major version and add them only when supported,
rem otherwise the JVM would fail to start with "Unrecognized option".
set "JVM_ARGS=-Djava.library.path=target/native"
set "JAVA_RAW="
for /f "tokens=3" %%v in ('java -version 2^>^&1 ^| findstr /c:"version"') do (
  set "JAVA_RAW=%%~v"
  goto :java_found
)
:java_found
set "JAVA_MAJOR="
if defined JAVA_RAW (
  for /f "tokens=1,2 delims=." %%a in ("%JAVA_RAW%") do (
    if "%%a"=="1" (set "JAVA_MAJOR=%%b") else (set "JAVA_MAJOR=%%a")
  )
)
echo Detected Java version: %JAVA_RAW% (major: %JAVA_MAJOR%)
if defined JAVA_MAJOR (
  if %JAVA_MAJOR% GEQ 24 set "JVM_ARGS=%JVM_ARGS% --enable-native-access=ALL-UNNAMED --sun-misc-unsafe-memory-access=allow"
)

rem Auto-open the browser once the app responds (background helper window).
start "open-browser" /min cmd /c "%~dp0open-browser.cmd"

call mvnw.cmd spring-boot:run "-Dspring-boot.run.jvmArguments=%JVM_ARGS%"
endlocal
