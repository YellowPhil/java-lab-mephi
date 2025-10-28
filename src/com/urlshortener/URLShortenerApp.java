package com.urlshortener;

import java.awt.Desktop;
import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class URLShortenerApp {
    private LinkService linkService;
    private User currentUser;
    private Scanner scanner;
    private DateTimeFormatter formatter;

    public URLShortenerApp() {
        this.linkService = new LinkService();
        this.currentUser = new User();
        this.scanner = new Scanner(System.in);
        this.formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    }

    public void run() {
        System.out.println("=== Сервис сокращения ссылок ===");
        System.out.println("Ваш UUID: " + currentUser.getUserId());
        System.out.println();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    createLink();
                    break;
                case "2":
                    openLink();
                    break;
                case "3":
                    showMyLinks();
                    break;
                case "4":
                    deleteLink();
                    break;
                case "5":
                    showStats();
                    break;
                case "0":
                    running = false;
                    System.out.println("До свидания!");
                    break;
                default:
                    System.out.println("Неверный выбор. Попробуйте снова.");
            }
            System.out.println();
        }

        scanner.close();
    }

    private void printMenu() {
        System.out.println("--- Меню ---");
        System.out.println("1. Создать короткую ссылку");
        System.out.println("2. Перейти по короткой ссылке");
        System.out.println("3. Мои ссылки");
        System.out.println("4. Удалить ссылку");
        System.out.println("5. Статистика");
        System.out.println("0. Выход");
        System.out.print("Ваш выбор: ");
    }

    private void createLink() {
        System.out.print("Введите длинный URL: ");
        String originalUrl = scanner.nextLine().trim();

        if (originalUrl.isEmpty()) {
            System.out.println("URL не может быть пустым!");
            return;
        }

        System.out.print("Введите лимит переходов: ");
        String limitStr = scanner.nextLine().trim();
        
        int clickLimit;
        try {
            clickLimit = Integer.parseInt(limitStr);
            if (clickLimit <= 0) {
                System.out.println("Лимит должен быть положительным числом!");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Неверный формат числа!");
            return;
        }

        String shortUrl = linkService.createShortLink(originalUrl, currentUser.getUserId(), clickLimit);
        System.out.println("Короткая ссылка создана: " + shortUrl);
        System.out.println("Время жизни: 24 часа");
    }

    private void openLink() {
        System.out.print("Введите короткую ссылку: ");
        String shortUrl = scanner.nextLine().trim();

        String result = linkService.processClick(shortUrl);

        if (result.startsWith("Ошибка:")) {
            System.out.println(result);
        } else {
            System.out.println("Открываю: " + result);
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(new URI(result));
                } else {
                    System.out.println("Браузер не поддерживается на этой системе");
                }
            } catch (Exception e) {
                System.out.println("Не удалось открыть браузер: " + e.getMessage());
            }
        }
    }

    private void showMyLinks() {
        List<Link> userLinks = linkService.getUserLinks(currentUser.getUserId());

        if (userLinks.isEmpty()) {
            System.out.println("У вас нет активных ссылок");
            return;
        }

        System.out.println("=== Ваши ссылки ===");
        for (Link link : userLinks) {
            System.out.println("Короткая: clck.ru/" + link.getShortCode());
            System.out.println("Оригинальная: " + link.getOriginalUrl());
            System.out.println("Переходы: " + link.getClickCount() + "/" + link.getClickLimit());
            System.out.println("Создана: " + link.getCreatedAt().format(formatter));
            System.out.println("Истекает: " + link.getExpiresAt().format(formatter));
            System.out.println("Статус: " + (link.canUse() ? "Активна" : "Недоступна"));
            System.out.println("---");
        }
    }

    private void deleteLink() {
        System.out.print("Введите короткую ссылку для удаления: ");
        String shortUrl = scanner.nextLine().trim();

        boolean deleted = linkService.deleteLink(shortUrl, currentUser.getUserId());

        if (deleted) {
            System.out.println("Ссылка успешно удалена");
        } else {
            System.out.println("Ссылка не найдена или не принадлежит вам");
        }
    }

    private void showStats() {
        System.out.println("=== Статистика ===");
        System.out.println("Всего активных ссылок в системе: " + linkService.getTotalLinks());
        System.out.println("Ваших активных ссылок: " + linkService.getUserLinks(currentUser.getUserId()).size());
    }

    public static void main(String[] args) {
        URLShortenerApp app = new URLShortenerApp();
        app.run();
    }
}

