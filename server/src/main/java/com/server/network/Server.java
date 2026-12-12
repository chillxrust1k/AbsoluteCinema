package com.server.network;

import com.server.config.DataInitializer;
import com.server.config.SessionConfig;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ResourceBundle;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Точка входа сервера: принимает TCP-подключения и обслуживает каждое в отдельном потоке.
 */
public class Server {
    private static final AtomicInteger clientCount = new AtomicInteger();

    public static void main(String[] args) {
        ResourceBundle bundle = ResourceBundle.getBundle("server");
        int port = Integer.parseInt(env("SERVER_PORT", bundle.getString("SERVER_PORT").trim()));

        System.out.println("Подключение к БД...");
        SessionConfig.getInstance();
        DataInitializer.run();
        System.out.println("БД готова");

        ExecutorService pool = Executors.newCachedThreadPool();
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Сервер запущен на порту " + port);
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Новое подключение, клиентов: " + clientCount.incrementAndGet());
                pool.submit(new ClientThread(socket));
            }
        } catch (IOException e) {
            System.err.println("Сервер остановлен: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }

    static void onClientDisconnected() {
        System.out.println("Клиент отключился, клиентов: " + clientCount.decrementAndGet());
    }

    private static String env(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
