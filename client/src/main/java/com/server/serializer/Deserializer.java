package com.server.serializer;

import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

public class Deserializer {
    public <T> T extractData(String data, Type type) {
        if (data == null) {
            return null;
        }
        try {
            return Serializer.gson().fromJson(data, type);
        } catch (JsonSyntaxException e) {
            System.err.println("Ошибка разбора ответа сервера: " + e.getMessage());
            return null;
        }
    }

    public <T> List<T> extractListData(String data, Class<T> classOfT) {
        Type listType = TypeToken.getParameterized(List.class, classOfT).getType();
        List<T> list = extractData(data, listType);
        return list == null ? List.of() : list;
    }
}
