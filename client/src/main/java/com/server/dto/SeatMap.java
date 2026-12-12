package com.server.dto;

import com.server.model.entities.Screening;
import com.server.model.entities.Seat;
import lombok.Data;

import java.util.List;

@Data
public class SeatMap {
    private Screening screening;
    private List<Seat> seats;
    private List<Integer> takenSeatIds;
}
