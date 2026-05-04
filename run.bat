@echo off
setlocal

REM ── Paths ────────────────────────────────────────────────────────────
set FX=C:\javafx-sdk-21\lib
set LIB=%~dp0lib\sqlite-jdbc-3.45.1.0.jar
set SRC=%~dp0src
set RES=%~dp0resources
set OUT=%~dp0out

REM ── Clean & prepare output ────────────────────────────────────────────
if exist "%OUT%" rmdir /s /q "%OUT%"
mkdir "%OUT%"

REM ── Copy resources (CSS) into output so they are on classpath ─────────
xcopy /E /I /Q "%RES%" "%OUT%" >nul

REM ── Collect all .java sources ─────────────────────────────────────────
set SOURCES=
for /R "%SRC%" %%f in (*.java) do set SOURCES=!SOURCES! "%%f"

REM ── Enable delayed expansion for variable accumulation ────────────────
setlocal enabledelayedexpansion
set SOURCES=
for /R "%SRC%" %%f in (*.java) do set SOURCES=!SOURCES! "%%f"

echo Compiling sources...
javac ^
  --module-path "%FX%" ^
  --add-modules javafx.controls,javafx.fxml ^
  -cp "%LIB%" ^
  -d "%OUT%" ^
  !SOURCES!

if %ERRORLEVEL% NEQ 0 (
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
