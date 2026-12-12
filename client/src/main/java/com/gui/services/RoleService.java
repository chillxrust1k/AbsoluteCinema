package com.gui.services;

import com.server.enums.Operation;
import com.server.network.Response;
import com.server.network.ServerClient;

public class RoleService {
    public Response getAll() {
        return ServerClient.send(Operation.GET_ALL_ROLES, null);
    }
}
