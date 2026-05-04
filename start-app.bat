@echo off
setlocal EnableDelayedExpansion

set "FX=C:\javafx-sdk-21\lib"
set "LIB=%~dp0lib\sqlite-jdbc-3.45.1.0.jar"
set "SRC=%~dp0src"
set "RES=%~dp0resources"
set "OUT=%~dp0out"

if exist "%OUT%" rmdir /s /q "%OUT%"
mkdir "%OUT%"

if exist "%RES%" xcopy /E /I /Q "%RES%" "%OUT%" >nul

set "SOURCES="
for /R "%SRC%" %%f in (*.java) do (
    set "SOURCES=!SOURCES! "%%f""
)

echo Compiling sources...
javac ^
  --module-path "%FX%" ^
  --add-modules javafx.controls,javafx.fxml ^
  -cp "%LIB%" ^
  -d "%OUT%" ^
  !SOURCES!

if errorlevel 1 (
    echo.
    echo [ERROR] Compilation failed.
    pause
    exit /b 1
)

echo.
echo Running Library Management System...
echo.
java ^
  --module-path "%FX%" ^
  --add-modules javafx.controls,javafx.fxml ^
  -cp "%OUT%;%LIB%" ^
  Main

endlocal
