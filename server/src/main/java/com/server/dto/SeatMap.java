package com.server.dto;

import com.google.gson.annotations.Expose;
import com.server.model.entities.Screening;
import com.server.model.entities.Seat;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/** Схема зала для сеанса: все места и id занятых. */
@Getter
@AllArgsConstructor
public class SeatMap {
    @Expose private Screening screening;
    @Expose private List<Seat> seats;
    @Expose private List<Integer> takenSeatIds;
}
