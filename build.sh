#!/bin/bash

# Скрипт сборки проекта URL Shortener

echo "=== Компиляция проекта ==="

# Очистка директории bin
rm -rf bin/*

# Компиляция исходного кода
javac -d bin -sourcepath src src/com/urlshortener/*.java

if [ $? -eq 0 ]; then
    echo "Компиляция успешна!"
    
    echo ""
    echo "=== Создание JAR файла ==="
    
    # Создание JAR файла
    cd bin
    jar cfm ../URLShortener.jar ../MANIFEST.MF com/urlshortener/*.class
    cd ..
    
    if [ $? -eq 0 ]; then
        echo "JAR файл создан: URLShortener.jar"
        echo ""
        echo "=== Сборка завершена успешно! ==="
        echo ""
        echo "Для запуска приложения выполните:"
        echo "  java -jar URLShortener.jar"
        echo ""
        echo "или"
        echo "  ./run.sh"
    else
        echo "Ошибка при создании JAR файла!"
        exit 1
    fi
else
    echo "Ошибка компиляции!"
    exit 1
fi

