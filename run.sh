#!/bin/bash

# Скрипт запуска приложения URL Shortener

if [ ! -f "URLShortener.jar" ]; then
    echo "JAR файл не найден. Выполняется сборка..."
    ./build.sh
    echo ""
fi

echo "=== Запуск URL Shortener ==="
echo ""

java -jar URLShortener.jar

