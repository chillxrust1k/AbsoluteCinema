package com.server.services;

import com.server.exceptions.ResponseException;
import com.server.interfaces.Service;
import com.server.model.entities.Seat;
import com.server.repositories.SeatDAO;

import java.util.List;

public class SeatService implements Service<Seat> {
    private final SeatDAO seatDAO = new SeatDAO();

    @Override
    public Seat findEntity(int id) {
        return seatDAO.findById(id);
    }

    @Override
    public void saveEntity(Seat seat) {
        seatDAO.save(seat);
    }

    @Override
    public void deleteEntity(Seat seat) {
        seatDAO.delete(seat);
    }

    @Override
    public void updateEntity(Seat seat) {
        seatDAO.update(seat);
    }

    @Override
    public List<Seat> findAllEntities() {
        return seatDAO.findAll();
    }

    public Seat createSeat(Seat seat) throws ResponseException {
        saveEntity(seat);
        return seat;
    }

    public Seat updateSeat(Seat updatedSeat) throws ResponseException {
        Seat existingSeat = findEntity(updatedSeat.getId());

        if (existingSeat == null) {
            throw new ResponseException("Seat not found");
        }

        updateEntity(updatedSeat);
        return updatedSeat;
    }
}