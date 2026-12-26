@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
if not exist build\PropertyRental.jar (
  call build.bat
  if errorlevel 1 (
    pause
    exit /b 1
  )
)
java -Dfile.encoding=UTF-8 -jar build\PropertyRental.jar
pause
