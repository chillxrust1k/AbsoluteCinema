package com.server.controllers;

import com.server.exceptions.ResponseException;
import com.server.model.entities.User;
import com.server.network.ClientSession;
import com.server.network.Request;
import com.server.network.Response;
import com.server.serializer.Deserializer;
import com.server.serializer.Serializer;
import com.server.services.PersonService;
import com.server.services.RoleService;
import com.server.services.TicketService;
import com.server.services.UserService;

import java.util.List;

public class UserController {
    private final UserService userService;
    private final PersonService personService;
    private final RoleService roleService;
    private final Deserializer deserializer = new Deserializer();

    public UserController(UserService userService, PersonService personService, RoleService roleService) {
        this.userService = userService;
        this.personService = personService;
        this.roleService = roleService;
    }

    public UserController() {
        this(new UserService(), new PersonService(), new RoleService());
    }

    public Response login(Request request, ClientSession session) {
        User credentials = (User) deserializer.extractData(request);
        User user = userService.login(credentials);
        session.setUser(user);
        return new Response(true, "Вход выполнен", Serializer.toJson(UserService.withoutPassword(user)));
    }

    public Response register(Request request, ClientSession session) {
        if (!(deserializer.extractData(request) instanceof User user) || user.getPerson() == null) {
            return new Response(false, "Некорректные данные пользователя", null);
        }
        User registered = userService.register(user, personService, roleService);
        session.setUser(registered);
        return new Response(true, "Регистрация прошла успешно", Serializer.toJson(UserService.withoutPassword(registered)));
    }

    public Response logout(ClientSession session) {
        session.setUser(null);
        return new Response(true, "Выход выполнен", null);
    }

    public Response updateProfile(Request request, ClientSession session) {
        requireAuthenticated(session);
        if (!(deserializer.extractData(request) instanceof User changes)) {
            return new Response(false, "Некорректные данные пользователя", null);
        }
        User updated = userService.updateProfile(changes, session.getUser(), personService);
        if (updated.getId().equals(session.getUser().getId())) {
            session.setUser(updated);
        }
        return new Response(true, "Профиль обновлён", Serializer.toJson(UserService.withoutPassword(updated)));
    }

    public Response getAllUsers(ClientSession session) {
        requireAdmin(session);
        List<User> users = userService.findAllEntities().stream().map(UserService::withoutPassword).toList();
        return new Response(true, "Список пользователей", Serializer.toJson(users));
    }

    public Response deleteUser(Request request, ClientSession session) {
        requireAdmin(session);
        String username = (String) deserializer.extractData(request);
        User found = userService.findByUsername(username);
        if (found == null) {
            return new Response(false, "Пользователь не найден", null);
        }
        if (found.getId().equals(session.getUser().getId())) {
            return new Response(false, "Нельзя удалить самого себя", null);
        }
        new TicketService().deleteAllOf(found);
        userService.deleteEntity(found);
        personService.deleteEntity(found.getPerson());
        return new Response(true, "Пользователь удалён", null);
    }

    static void requireAuthenticated(ClientSession session) {
        if (!session.isAuthenticated()) {
            throw new ResponseException("Сначала войдите в систему");
        }
    }

    static void requireAdmin(ClientSession session) {
        requireAuthenticated(session);
        if (!session.isAdmin()) {
            throw new ResponseException("Действие доступно только администратору");
        }
    }
}
