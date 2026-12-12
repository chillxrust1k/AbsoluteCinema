package com.server.network;

import com.server.controllers.CinemaController;
import com.server.controllers.RoleController;
import com.server.controllers.UserController;
import com.server.enums.Operation;
import com.server.exceptions.ResponseException;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Обслуживает одно подключение клиента: читает запросы и отправляет ответы.
 */
public class ClientThread implements Runnable {
    private final Socket clientSocket;
    private final ClientSession session = new ClientSession();

    private final UserController userController = new UserController();
    private final RoleController roleController = new RoleController();
    private final CinemaController cinemaController = new CinemaController();

    public ClientThread(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        try (
                ObjectOutputStream output = new ObjectOutputStream(clientSocket.getOutputStream());
                ObjectInputStream input = new ObjectInputStream(clientSocket.getInputStream())
        ) {
            boolean keepRunning = true;
            while (keepRunning) {
                Object received = input.readObject();
                Response response;
                if (received instanceof Request request) {
                    response = processRequest(request);
                    keepRunning = request.getOperation() != Operation.DISCONNECT;
                } else {
                    response = new Response(false, "Некорректный запрос", null);
                }
                output.writeObject(response);
                output.flush();
            }
        } catch (EOFException e) {
            // клиент закрыл соединение
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка соединения: " + e.getMessage());
        } finally {
            closeConnection();
        }
    }

    Response processRequest(Request request) {
        System.out.println("Запрос " + request.getOperation() + " в " + Thread.currentThread().getName());
        try {
            return switch (request.getOperation()) {
                case LOGIN -> userController.login(request, session);
                case REGISTER -> userController.register(request, session);
                case LOGOUT -> userController.logout(session);
                case DISCONNECT -> new Response(true, "Соединение закрыто", null);

                case UPDATE_USER -> userController.updateProfile(request, session);
                case GET_ALL_USERS -> userController.getAllUsers(session);
                case DELETE_USER -> userController.deleteUser(request, session);
                case GET_ALL_ROLES -> roleController.getAllRoles();

                case GET_ALL_MOVIES -> cinemaController.getAllMovies(session);
                case CREATE_MOVIE -> cinemaController.createMovie(request, session);
                case UPDATE_MOVIE -> cinemaController.updateMovie(request, session);
                case DELETE_MOVIE -> cinemaController.deleteMovie(request, session);

                case GET_ALL_SCREENINGS -> cinemaController.getAllScreenings(session);
                case CREATE_SCREENING -> cinemaController.createScreening(request, session);
                case UPDATE_SCREENING -> cinemaController.updateScreening(request, session);
                case DELETE_SCREENING -> cinemaController.deleteScreening(request, session);

                case GET_SEATS_FOR_SCREENING -> cinemaController.getSeatsForScreening(request, session);
                case BUY_TICKETS -> cinemaController.buyTickets(request, session);
                case GET_MY_TICKETS -> cinemaController.getMyTickets(session);
                case CANCEL_TICKET -> cinemaController.cancelTicket(request, session);
            };
        } catch (ResponseException | IllegalArgumentException e) {
            return new Response(false, e.getMessage(), null);
        } catch (Exception e) {
            e.printStackTrace();
            return new Response(false, "Внутренняя ошибка сервера", null);
        }
    }

    private void closeConnection() {
        try {
            clientSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            Server.onClientDisconnected();
        }
    }
}
