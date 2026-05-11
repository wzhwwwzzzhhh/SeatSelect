package com.seat.selection.service.impl;

import com.seat.selection.common.StatusCode;
import com.seat.selection.entity.Room;
import com.seat.selection.entity.Seat;
import com.seat.selection.mapper.RoomMapper;
import com.seat.selection.mapper.SeatMapper;
import com.seat.selection.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class RoomServiceImpl implements RoomService {

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Override
    public List<Room> getAllRooms() {
        return roomMapper.findAll();
    }

    @Override
    public Room getRoomById(Integer id) {
        Room room = roomMapper.findById(id);
        if (room == null) {
            throw new BusinessException(StatusCode.NOT_FOUND, "自习室不存在");
        }
        return room;
    }

    @Override
    public Room createRoom(Room room) {
        roomMapper.insert(room);
        return room;
    }

    @Override
    public Room updateRoom(Room room) {
        getRoomById(room.getId());
        roomMapper.update(room);
        return roomMapper.findById(room.getId());
    }

    @Override
    @Transactional
    public void deleteRoom(Integer id) {
        getRoomById(id);
        seatMapper.deleteByRoomId(id);
        roomMapper.deleteById(id);
    }

    @Override
    public List<Seat> getSeatsByRoomId(Integer roomId) {
        return seatMapper.findByRoomId(roomId);
    }

    @Override
    public List<Seat> getAvailableSeats(Integer roomId, LocalDate date, Integer startHour, Integer endHour) {
        return seatMapper.findAvailableByRoomIdAndDate(roomId, date, startHour, endHour);
    }

    @Override
    public Seat createSeat(Seat seat) {
        seat.setQrCode("seat://" + seat.getRoomId() + "-" + seat.getSeatNumber());
        seatMapper.insert(seat);
        roomMapper.updateTotalSeats(seat.getRoomId(), seatMapper.countByRoomId(seat.getRoomId()));
        return seat;
    }

    @Override
    public Seat updateSeat(Seat seat) {
        seatMapper.update(seat);
        return seatMapper.findById(seat.getId());
    }

    @Override
    public void toggleSeatStatus(Integer seatId, Integer status) {
        Seat seat = seatMapper.findById(seatId);
        if (seat == null) {
            throw new BusinessException(StatusCode.NOT_FOUND, "座位不存在");
        }
        seatMapper.updateStatus(seatId, status);
    }

    @Override
    @Transactional
    public void deleteSeat(Integer seatId) {
        Seat seat = seatMapper.findById(seatId);
        if (seat == null) {
            throw new BusinessException(StatusCode.NOT_FOUND, "座位不存在");
        }
        seatMapper.deleteById(seatId);
        roomMapper.updateTotalSeats(seat.getRoomId(), seatMapper.countByRoomId(seat.getRoomId()));
    }

    @Override
    public void syncRoomSeatCount(Integer roomId) {
        roomMapper.updateTotalSeats(roomId, seatMapper.countByRoomId(roomId));
    }
}
