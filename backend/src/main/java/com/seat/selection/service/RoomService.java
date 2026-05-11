package com.seat.selection.service;

import com.seat.selection.entity.Room;
import com.seat.selection.entity.Seat;

import java.time.LocalDate;
import java.util.List;

public interface RoomService {
    List<Room> getAllRooms();

    Room getRoomById(Integer id);

    Room createRoom(Room room);

    Room updateRoom(Room room);

    void deleteRoom(Integer id);

    List<Seat> getSeatsByRoomId(Integer roomId);

    List<Seat> getAvailableSeats(Integer roomId, LocalDate date, Integer startHour, Integer endHour);

    Seat createSeat(Seat seat);

    Seat updateSeat(Seat seat);

    void toggleSeatStatus(Integer seatId, Integer status);

    void deleteSeat(Integer seatId);

    void syncRoomSeatCount(Integer roomId);
}
