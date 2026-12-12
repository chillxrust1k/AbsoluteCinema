package com.server.serializer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

import java.time.LocalDateTime;

public class Serializer {
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonSerializer<LocalDateTime>) (src, t, ctx) -> new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonDeserializer<LocalDateTime>) (json, t, ctx) -> LocalDateTime.parse(json.getAsString()))
            .create();

    private static final Gson EXPOSED_ONLY = GSON.newBuilder()
            .excludeFieldsWithoutExposeAnnotation()
            .create();

    /** Gson для чтения запросов (все поля). */
    public static Gson gson() {
        return GSON;
    }

    /** Ответы клиенту: только поля с @Expose, без служебных полей Hibernate. */
    public static String toJson(Object obj) {
        return EXPOSED_ONLY.toJson(obj);
    }
}
