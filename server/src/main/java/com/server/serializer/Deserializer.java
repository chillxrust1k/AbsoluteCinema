package com.server.serializer;

import com.google.gson.JsonSyntaxException;
import com.server.model.entities.User;
import com.server.network.Request;

import java.lang.reflect.Type;

public class Deserializer {

    /** Разбирает данные запроса в нужный тип. */
    public <T> T read(Request request, Type type) {
        try {
            return Serializer.gson().fromJson(request.getData(), type);
        } catch (JsonSyntaxException e) {
            throw new IllegalArgumentException("Некорректный JSON в запросе", e);
        }
    }

    /** Данные для пользовательских операций. */
    public Object extractData(Request request) {
        return switch (request.getOperation()) {
            case LOGIN, REGISTER, UPDATE_USER -> read(request, User.class);
            case DELETE_USER -> read(request, String.class);
            default -> null;
        };
    }
}
