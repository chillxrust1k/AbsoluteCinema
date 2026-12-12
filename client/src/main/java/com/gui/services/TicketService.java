package com.gui.services;

import com.server.dto.TicketPurchase;
import com.server.enums.Operation;
import com.server.network.Response;
import com.server.network.ServerClient;

import java.util.List;

public class TicketService {

    public Response seatMap(int screeningId) {
        return ServerClient.send(Operation.GET_SEATS_FOR_SCREENING, screeningId);
    }

    public Response buy(int screeningId, List<Integer> seatIds) {
        return ServerClient.send(Operation.BUY_TICKETS, new TicketPurchase(screeningId, seatIds));
    }

    public Response myTickets() {
        return ServerClient.send(Operation.GET_MY_TICKETS, null);
    }

    public Response cancel(int ticketId) {
        return ServerClient.send(Operation.CANCEL_TICKET, ticketId);
    }
}
