@echo off
setlocal EnableDelayedExpansion
rem ============================================================
rem  restore-db.cmd - Restore BridgeInspectionDB from a .bak file
rem  Works without SSMS; only needs sqlcmd (installed with SQL Server).
rem
rem  Usage: restore-db.cmd [bak-file] [server] [db-name]
rem    bak-file  default: SQLBackups\BridgeInspectionDB_release_20260718_120654.bak
rem    server    default: localhost
rem    db-name   default: BridgeInspectionDB
rem
rem  WARNING: restores WITH REPLACE - an existing same-name database
rem           on the target server will be overwritten.
rem ============================================================

set "BAK=%~1"
if "%BAK%"=="" set "BAK=%~dp0SQLBackups\BridgeInspectionDB_release_20260718_120654.bak"
set "SERVER=%~2"
if "%SERVER%"=="" set "SERVER=localhost"
set "DBNAME=%~3"
if "%DBNAME%"=="" set "DBNAME=BridgeInspectionDB"

if not exist "%BAK%" (
  echo [ERROR] Backup file not found: %BAK%
  exit /b 1
)
rem Normalize to an absolute path: SQL Server resolves relative paths
rem against its own backup directory, not against this script's folder.
for %%f in ("%BAK%") do set "BAK=%%~ff"

echo [1/4] Reading logical file names from backup...
set "TMP=%TEMP%\bm_filelist_%RANDOM%.txt"
sqlcmd -S "%SERVER%" -E -C -W -s "|" -h -1 -Q "SET NOCOUNT ON; RESTORE FILELISTONLY FROM DISK = N'%BAK%'" -o "%TMP%"
if errorlevel 1 (
  echo [ERROR] Cannot read the backup file.
  echo         If the error mentions "media family", the backup was striped across
  echo         multiple files - recreate it with a single .bak target and retry.
  del "%TMP%" 2>nul
  exit /b 1
)

set "LOGICAL_D="
set "LOGICAL_L="
for /f "usebackq tokens=1,3 delims=|" %%a in ("%TMP%") do (
  if "%%b"=="D" set "LOGICAL_D=%%a"
  if "%%b"=="L" set "LOGICAL_L=%%a"
)
del "%TMP%" 2>nul
if not defined LOGICAL_D (
  echo [ERROR] No data file found in the backup.
  exit /b 1
)
if not defined LOGICAL_L set "LOGICAL_L=%LOGICAL_D%_log"
echo       data: %LOGICAL_D%    log: %LOGICAL_L%

echo [2/4] Detecting default data/log paths of instance %SERVER% ...
for /f "usebackq delims=" %%d in (`sqlcmd -S "%SERVER%" -E -C -h -1 -W -Q "SET NOCOUNT ON; SELECT CAST(SERVERPROPERTY('InstanceDefaultDataPath') AS NVARCHAR(260))"`) do set "DATA_DIR=%%d"
for /f "usebackq delims=" %%d in (`sqlcmd -S "%SERVER%" -E -C -h -1 -W -Q "SET NOCOUNT ON; SELECT CAST(SERVERPROPERTY('InstanceDefaultLogPath') AS NVARCHAR(260))"`) do set "LOG_DIR=%%d"
if not defined DATA_DIR (
  echo [ERROR] Cannot query the SQL Server instance. Is SQL Server running and is
  echo         Windows authentication allowed for the current user?
  exit /b 1
)
if not defined LOG_DIR set "LOG_DIR=%DATA_DIR%"

echo [3/4] Restoring database [%DBNAME%] on %SERVER% ...
sqlcmd -S "%SERVER%" -E -C -b -Q "IF DB_ID(N'%DBNAME%') IS NOT NULL ALTER DATABASE [%DBNAME%] SET SINGLE_USER WITH ROLLBACK IMMEDIATE; RESTORE DATABASE [%DBNAME%] FROM DISK = N'%BAK%' WITH MOVE N'%LOGICAL_D%' TO N'%DATA_DIR%%DBNAME%.mdf', MOVE N'%LOGICAL_L%' TO N'%LOG_DIR%%DBNAME%_log.ldf', REPLACE, RECOVERY; ALTER DATABASE [%DBNAME%] SET MULTI_USER;"
if errorlevel 1 (
  echo [ERROR] Restore failed. See the messages above for details.
  exit /b 1
)

echo [4/4] Verifying...
sqlcmd -S "%SERVER%" -E -C -h -1 -W -Q "SET NOCOUNT ON; SELECT name, state_desc FROM sys.databases WHERE name = N'%DBNAME%'"
echo Done. Database [%DBNAME%] restored on %SERVER%.
endlocal
