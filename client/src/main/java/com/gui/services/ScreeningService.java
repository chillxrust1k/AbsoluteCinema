package com.gui.services;

import com.server.enums.Operation;
import com.server.model.entities.Screening;
import com.server.network.Response;
import com.server.network.ServerClient;

public class ScreeningService {

    public Response getAll() {
        return ServerClient.send(Operation.GET_ALL_SCREENINGS, null);
    }

    public Response save(Screening screening) {
        return ServerClient.send(screening.getId() == null ? Operation.CREATE_SCREENING : Operation.UPDATE_SCREENING, screening);
    }

    public Response delete(Screening screening) {
        return ServerClient.send(Operation.DELETE_SCREENING, screening.getId());
    }
}
