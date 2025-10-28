@echo off
REM Скрипт сборки проекта URL Shortener для Windows

echo === Компиляция проекта ===

REM Очистка директории bin
if exist bin rmdir /s /q bin
mkdir bin

REM Компиляция исходного кода
javac -d bin -sourcepath src src\com\urlshortener\*.java

if %errorlevel% equ 0 (
    echo Компиляция успешна!
    echo.
    echo === Создание JAR файла ===
    
    REM Создание JAR файла
    cd bin
    jar cfm ..\URLShortener.jar ..\MANIFEST.MF com\urlshortener\*.class
    cd ..
    
    if %errorlevel% equ 0 (
        echo JAR файл создан: URLShortener.jar
        echo.
        echo === Сборка завершена успешно! ===
        echo.
        echo Для запуска приложения выполните:
        echo   java -jar URLShortener.jar
        echo.
        echo или
        echo   run.bat
    ) else (
        echo Ошибка при создании JAR файла!
        exit /b 1
    )
) else (
    echo Ошибка компиляции!
    exit /b 1
)

