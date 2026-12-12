package com.server.network;

import com.server.enums.Operation;
import com.server.exceptions.NoConnectionException;
import com.server.model.entities.User;
import com.server.serializer.Serializer;
import lombok.Getter;
import lombok.Setter;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ResourceBundle;

/**
 * Единственное TCP-подключение клиента к серверу.
 */
public class ServerClient {
    private static ServerClient instance;

    @Getter
    @Setter
    private static User currentUser;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    private ServerClient() {
        connect();
    }

    public static synchronized ServerClient getInstance() {
        if (instance == null) {
            instance = new ServerClient();
        }
        return instance;
    }

    public static boolean isConnected() {
        return instance != null;
    }

    /**
     * Отправляет запрос и никогда не возвращает null:
     * при проблемах со связью возвращается неуспешный ответ с понятным текстом.
     */
    public static Response send(Operation operation, Object payload) {
        try {
            return getInstance().sendRequest(new Request(operation, Serializer.toJson(payload)));
        } catch (NoConnectionException e) {
            return new Response(false, e.getMessage(), null);
        }
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.getRole() != null
                && "Admin".equalsIgnoreCase(currentUser.getRole().getRole_name());
    }

    private void connect() {
        ResourceBundle bundle = ResourceBundle.getBundle("server");
        String address = env("SERVER_IP", bundle.getString("SERVER_IP").trim());
        int port = Integer.parseInt(env("SERVER_PORT", bundle.getString("SERVER_PORT").trim()));

        try {
            socket = new Socket(address, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) {
            throw new NoConnectionException("Нет связи с сервером " + address + ":" + port);
        }
    }

    public synchronized Response sendRequest(Request request) {
        try {
            out.writeObject(request);
            out.flush();
            return (Response) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            closeQuietly();
            return new Response(false, "Соединение с сервером потеряно", null);
        }
    }

    public static synchronized void disconnect() {
        currentUser = null;
        if (instance != null) {
            instance.sendRequest(new Request(Operation.DISCONNECT, null));
            instance.closeQuietly();
        }
    }

    private void closeQuietly() {
        try {
            socket.close();
        } catch (IOException ignored) {
            // соединение уже закрыто
        }
        synchronized (ServerClient.class) {
            if (instance == this) {
                instance = null;
            }
        }
    }

    private static String env(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
