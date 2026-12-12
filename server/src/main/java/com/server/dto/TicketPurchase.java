package com.server.dto;

import lombok.Data;

import java.util.List;

/** Запрос на покупку: сеанс и выбранные места. */
@Data
public class TicketPurchase {
    private Integer screeningId;
    private List<Integer> seatIds;
}
