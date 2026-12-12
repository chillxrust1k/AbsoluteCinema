package com.server.network;

import com.server.model.entities.User;
import com.server.security.Roles;
import lombok.Getter;
import lombok.Setter;

/**
 * Состояние одного подключения: кто вошёл в систему через этот сокет.
 * Сервер доверяет только этому объекту, а не данным о пользователе из запроса.
 */
@Getter
@Setter
public class ClientSession {
    private User user;

    public boolean isAuthenticated() {
        return user != null;
    }

    public boolean isAdmin() {
        return Roles.isAdmin(user);
    }
}
