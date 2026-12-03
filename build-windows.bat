@echo off
setlocal
cd /d "%~dp0"

rem Locate the JDK that backs the `java` on PATH.
for /f "tokens=2 delims==" %%i in ('java -XshowSettings:properties -version 2^>^&1 ^| findstr /C:"java.home ="') do (
    for /f "tokens=*" %%j in ("%%i") do set "JAVA_HOME=%%j"
)

if not defined JAVA_HOME (
    echo ERROR: Could not locate a JDK. Install Java 17+ and put java on PATH.
    exit /b 1
)

if not exist "lib\sqlite-jdbc-3.54.1.0.jar" (
    echo ERROR: lib\sqlite-jdbc-3.54.1.0.jar was not found.
    exit /b 1
)

if not exist "%JAVA_HOME%\bin\jpackage.exe" (
    echo ERROR: jpackage was not found in "%JAVA_HOME%\bin".
    echo A full JDK 17 or newer is required.
    exit /b 1
)

echo Using JDK: %JAVA_HOME%

if exist build rmdir /s /q build
if exist dist rmdir /s /q dist
mkdir build\classes

echo Compiling...
dir /s /b src\*.java > build\sources.txt
"%JAVA_HOME%\bin\javac.exe" -cp "lib\*" -d build\classes @build\sources.txt
if errorlevel 1 exit /b 1

echo Building jar...
copy /Y lib\sqlite-jdbc-3.54.1.0.jar build\ >nul
> build\MANIFEST.MF echo Main-Class: App
>> build\MANIFEST.MF echo Class-Path: sqlite-jdbc-3.54.1.0.jar
"%JAVA_HOME%\bin\jar.exe" --create --file build\tasks.jar --manifest build\MANIFEST.MF -C build\classes .
if errorlevel 1 exit /b 1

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
