package com.seat.selection.service;

import com.seat.selection.dto.ReservationRequest;
import com.seat.selection.entity.Reservation;

import java.util.List;

public interface ReservationService {
    Reservation createReservation(Integer userId, ReservationRequest request);

    void cancelReservation(Integer userId, Integer reservationId);

    void checkIn(Integer userId, Integer reservationId);

    List<Reservation> getUserReservations(Integer userId);

    List<Reservation> getAllReservations();

    void processAutoCheckIn();
}
