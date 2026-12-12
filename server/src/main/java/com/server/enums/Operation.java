package com.server.enums;

/**
 * Протокол клиент-сервер. Файл должен совпадать у клиента и сервера,
 * т.к. enum передаётся через Java-сериализацию по имени константы.
 */
public enum Operation {
    // Системные
    LOGIN,
    REGISTER,
    LOGOUT,
    DISCONNECT,

    // Пользователи
    UPDATE_USER,
    GET_ALL_USERS,
    DELETE_USER,
    GET_ALL_ROLES,

    // Фильмы
    GET_ALL_MOVIES,
    CREATE_MOVIE,
    UPDATE_MOVIE,
    DELETE_MOVIE,

    // Сеансы
    GET_ALL_SCREENINGS,
    CREATE_SCREENING,
    UPDATE_SCREENING,
    DELETE_SCREENING,

    // Места и билеты
    GET_SEATS_FOR_SCREENING,
    BUY_TICKETS,
    GET_MY_TICKETS,
    CANCEL_TICKET
}
