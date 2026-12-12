package com.server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class TicketPurchase {
    private Integer screeningId;
    private List<Integer> seatIds;
}
