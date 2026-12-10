@echo off
setlocal EnableExtensions EnableDelayedExpansion

title TernakKU - Run on Physical Android Phone

set "APP_DIR=%~dp0"
if "%APP_DIR:~-1%"=="\" set "APP_DIR=%APP_DIR:~0,-1%"
set "BACKEND_DIR=%APP_DIR%\..\UCP2PAM_backend"
set "APP_ID=com.example.ucp2_ternakku"
set "MAIN_ACTIVITY=com.example.ucp2_ternakku.MainActivity"
set "PORT=3000"
set "SKIP_BUILD=0"

if /I "%~1"=="--fast" set "SKIP_BUILD=1"
if /I "%~1"=="--no-build" set "SKIP_BUILD=1"

:: Ensure JAVA_HOME points to Android Studio JBR if not already set (needed when double-clicked)
if "%JAVA_HOME%"=="" (
    if exist "C:\Program Files\Android\Android Studio\jbr\bin\java.exe" (
        set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
    )
)

echo ==================================================
echo   TernakKU - Physical Android Phone Launcher
echo ==================================================
echo.

:: Read PORT from backend .env if present
if exist "%BACKEND_DIR%\.env" (
    for /f "usebackq tokens=1,* delims==" %%A in ("%BACKEND_DIR%\.env") do (
        if /I "%%A"=="PORT" if not "%%B"=="" set "PORT=%%B"
    )
)

:: 1. Locate ADB
set "ADB_EXE="
where adb >nul 2>&1
if %ERRORLEVEL%==0 (
    set "ADB_EXE=adb"
) else if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" (
    set "ADB_EXE=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
)

if "%ADB_EXE%"=="" (
    echo [ERROR] adb was not found on PATH or in %LOCALAPPDATA%\Android\Sdk\platform-tools\
    pause
    exit /b 1
)

:: 2. Ensure MySQL (port 3306) is running
echo [1/5] Checking XAMPP MySQL on port 3306...
netstat -ano | findstr /R /C:":3306 .*LISTENING" >nul 2>&1
if %ERRORLEVEL%==0 goto :mysql_running

echo       MySQL is not running. Attempting to start XAMPP MySQL...
if exist "D:\xampp\mysql_start.bat" (
    start "XAMPP MySQL" /min cmd /c "D:\xampp\mysql_start.bat"
) else if exist "C:\xampp\mysql_start.bat" (
    start "XAMPP MySQL" /min cmd /c "C:\xampp\mysql_start.bat"
) else (
    echo [ERROR] MySQL is not running and XAMPP was not found in D:\xampp or C:\xampp.
    echo         Please start MySQL in XAMPP Control Panel, then run this script again.
    pause
    exit /b 1
)

set "MYSQL_READY=0"
for /L %%I in (1,1,10) do (
    timeout /t 1 /nobreak >nul
    netstat -ano | findstr /R /C:":3306 .*LISTENING" >nul 2>&1
    if !ERRORLEVEL!==0 (
        set "MYSQL_READY=1"
        goto :mysql_check_done
    )
)
:mysql_check_done
if "!MYSQL_READY!"=="0" (
    echo [ERROR] MySQL did not start on port 3306. Open XAMPP Control Panel and start MySQL.
    pause
    exit /b 1
)
:mysql_running
echo       OK - MySQL is running on port 3306.

:: 3. Ensure Node.js Backend is running
echo [2/5] Checking TernakKU Backend on port %PORT%...
netstat -ano | findstr /R /C:":%PORT% .*LISTENING" >nul 2>&1
if %ERRORLEVEL%==0 goto :backend_running

if not exist "%BACKEND_DIR%\package.json" (
    echo [ERROR] Backend folder not found at "%BACKEND_DIR%".
    pause
    exit /b 1
)
echo       Backend is not running. Starting npm start in a new window...
start "TernakKU Backend Port %PORT%" cmd /k "cd /d "%BACKEND_DIR%" && npm start"

set "BACKEND_READY=0"
for /L %%I in (1,1,15) do (
    timeout /t 1 /nobreak >nul
    netstat -ano | findstr /R /C:":%PORT% .*LISTENING" >nul 2>&1
    if !ERRORLEVEL!==0 (
        set "BACKEND_READY=1"
        goto :backend_check_done
    )
)
:backend_check_done
if "!BACKEND_READY!"=="0" (
    echo [ERROR] Backend did not start on port %PORT%. Check the TernakKU Backend window.
    pause
    exit /b 1
)
:backend_running
echo       OK - Backend is listening on port %PORT%.

:: 4. Check connected Android phone and open ADB reverse tunnel
echo [3/5] Checking USB Android phone and setting ADB reverse tunnel...
set "DEVICE_STATUS=none"
for /f "skip=1 tokens=1,2" %%A in ('"%ADB_EXE%" devices') do (
    if /I "%%B"=="device" set "DEVICE_STATUS=device"
    if /I "%%B"=="unauthorized" if not "!DEVICE_STATUS!"=="device" set "DEVICE_STATUS=unauthorized"
)

if /I "%DEVICE_STATUS%"=="unauthorized" (
    echo [ERROR] Phone is unauthorized. Unlock your phone and tap Allow USB debugging, then re-run.
    pause
    exit /b 1
)
if /I "%DEVICE_STATUS%"=="none" (
    echo [ERROR] No Android phone detected. Check your USB cable and enable USB Debugging.
    pause
    exit /b 1
)

"%ADB_EXE%" reverse tcp:%PORT% tcp:%PORT%
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Failed to set adb reverse tcp:%PORT% tcp:%PORT%.
    pause
    exit /b 1
)
echo       Active reverse tunnels:
"%ADB_EXE%" reverse --list

:: 5. Build and install debug APK unless --fast is passed
if "%SKIP_BUILD%"=="1" (
    echo [4/5] Skipping Gradle build - fast mode...
    goto :launch_app
)

echo [4/5] Building and installing debug APK on phone...
cd /d "%APP_DIR%"
call "%APP_DIR%\gradlew.bat" installDebug
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Gradle installDebug failed.
    pause
    exit /b 1
)

:launch_app
:: 6. Launch TernakKU on phone
echo [5/5] Launching TernakKU on phone...
"%ADB_EXE%" shell am start -n %APP_ID%/%MAIN_ACTIVITY%
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Failed to launch %APP_ID%/%MAIN_ACTIVITY%.
    pause
    exit /b 1
)

echo.
echo ==================================================
echo   DONE - TernakKU is running and connected to
echo   http://localhost:%PORT%/ via USB reverse tunnel.
echo ==================================================
echo.
pause
exit /b 0
