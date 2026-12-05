@echo off
setlocal
cd /d "%~dp0"

where mvn >nul 2>nul
if errorlevel 1 (
    echo ERROR: Maven ^(mvn^) was not found on PATH. Install Maven 3.9+ and try again.
    exit /b 1
)

rem Locate the JDK that backs the `java` on PATH.
for /f "tokens=2 delims==" %%i in ('java -XshowSettings:properties -version 2^>^&1 ^| findstr /C:"java.home ="') do (
    for /f "tokens=*" %%j in ("%%i") do set "JAVA_HOME=%%j"
)

if not defined JAVA_HOME (
    echo ERROR: Could not locate a JDK. Install Java 17+ and put java on PATH.
    exit /b 1
)

if not exist "%JAVA_HOME%\bin\jpackage.exe" (
    echo ERROR: jpackage was not found in "%JAVA_HOME%\bin".
    echo A full JDK 17 or newer is required.
    exit /b 1
)

echo Using JDK: %JAVA_HOME%

echo Building with Maven...
call mvn -q clean package
if errorlevel 1 exit /b 1

if exist build rmdir /s /q build
if exist dist rmdir /s /q dist
mkdir build
copy /Y target\tasks.jar build\ >nul

echo Packaging Windows executable...
"%JAVA_HOME%\bin\jpackage.exe" ^
    --type app-image ^
    --name tasks ^
    --app-version 1.0.0 ^
    --vendor "hex-task" ^
    --description "Task management CLI" ^
    --input build ^
    --main-jar tasks.jar ^
    --main-class App ^
    --win-console ^
    --dest dist
if errorlevel 1 exit /b 1

echo Creating distribution zip...
powershell -NoProfile -Command "Compress-Archive -Path 'dist\tasks' -DestinationPath 'dist\tasks-windows.zip' -Force"
if errorlevel 1 exit /b 1

echo.
echo Done.
echo   Executable: dist\tasks\tasks.exe
echo   Zip:        dist\tasks-windows.zip
endlocal
