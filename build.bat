@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
where javac >nul 2>nul
if errorlevel 1 (
  echo JDK 21 or newer is required. Add its bin folder to PATH.
  exit /b 1
)
where jar >nul 2>nul
if errorlevel 1 (
  echo The JDK jar tool is missing. Set JAVA_HOME to a JDK 21+ installation.
  exit /b 1
)
if not exist build\classes mkdir build\classes
javac --release 21 -encoding UTF-8 -d build\classes *.java
if errorlevel 1 exit /b 1
jar --create --file build\PropertyRental.jar --main-class models.Main -C build\classes .
if errorlevel 1 exit /b 1
echo Built build\PropertyRental.jar
