@echo off
REM Скрипт запуска приложения URL Shortener для Windows

if not exist URLShortener.jar (
    echo JAR файл не найден. Выполняется сборка...
    call build.bat
    echo.
)

echo === Запуск URL Shortener ===
echo.

java -jar URLShortener.jar

