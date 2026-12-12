package com.gui.services;

import com.server.enums.Operation;
import com.server.model.entities.Movie;
import com.server.network.Response;
import com.server.network.ServerClient;

public class MovieService {

    public Response getAll() {
        return ServerClient.send(Operation.GET_ALL_MOVIES, null);
    }

    public Response save(Movie movie) {
        return ServerClient.send(movie.getId() == null ? Operation.CREATE_MOVIE : Operation.UPDATE_MOVIE, movie);
    }

    public Response delete(Movie movie) {
        return ServerClient.send(Operation.DELETE_MOVIE, movie.getId());
    }
}
