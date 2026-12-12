package com.gui.services;

import com.server.enums.Operation;
import com.server.model.entities.Person;
import com.server.model.entities.User;
import com.server.network.Response;
import com.server.network.ServerClient;
import com.server.serializer.Deserializer;

import java.util.List;

public class UserService {
    private final Deserializer deserializer = new Deserializer();

    /** Вход: при успехе текущий пользователь сохраняется в ServerClient. */
    public Response login(String username, String password) {
        User credentials = new User();
        credentials.setUsername(username);
        credentials.setPassword(password);
        return rememberUser(ServerClient.send(Operation.LOGIN, credentials));
    }

    public Response register(String username, String password, String firstName, String lastName, String email) {
        Person person = new Person();
        person.setFirst_name(firstName);
        person.setLast_name(lastName);
        person.setEmail(email);

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setPerson(person);
        return rememberUser(ServerClient.send(Operation.REGISTER, user));
    }

    public Response updateUser(User user) {
        return rememberUser(ServerClient.send(Operation.UPDATE_USER, user));
    }

    public List<User> getAll(Response response) {
        return deserializer.extractListData(response.getData(), User.class);
    }

    public Response getAll() {
        return ServerClient.send(Operation.GET_ALL_USERS, null);
    }

    public Response delete(String username) {
        return ServerClient.send(Operation.DELETE_USER, username);
    }

    private Response rememberUser(Response response) {
        if (response.isSuccess()) {
            User user = deserializer.extractData(response.getData(), User.class);
            if (user != null && (ServerClient.getCurrentUser() == null
                    || user.getId().equals(ServerClient.getCurrentUser().getId()))) {
                ServerClient.setCurrentUser(user);
            }
        }
        return response;
    }
}
