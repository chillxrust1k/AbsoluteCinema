package com;

/**
 * Точка входа для запуска из jar-файла (java -jar cinema-client.jar).
 * JavaFX требует, чтобы main-класс в «толстом» jar не наследовал Application.
 */
public class Launcher {
    public static void main(String[] args) {
        Main.main(args);
    }
}
