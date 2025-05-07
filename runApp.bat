@echo off
set JAVAFX_PATH=C:\javafx-sdk-24.0.1\lib
set SQLITE_JDBC_PATH=lib\sqlite-jdbc-3.49.1.0.jar
set OUT_DIR=out

echo Derleniyor...
if not exist %OUT_DIR% mkdir %OUT_DIR%
javac --module-path "%JAVAFX_PATH%" --add-modules javafx.controls -cp "%SQLITE_JDBC_PATH%" -d %OUT_DIR% src\*.java

if %ERRORLEVEL% NEQ 0 (
    echo Derleme hatası oluştu!
    pause
    exit /b
)

echo Çalıştırılıyor...
java --module-path "%JAVAFX_PATH%" --add-modules javafx.controls -cp "%OUT_DIR%;%SQLITE_JDBC_PATH%" Main
pause
