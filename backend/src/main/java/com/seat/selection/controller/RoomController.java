package com.seat.selection.controller;

import com.seat.selection.common.Result;
import com.seat.selection.entity.Seat;
import com.seat.selection.service.RoomService;
import com.seat.selection.service.impl.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @GetMapping
    public Result<?> getAllRooms() {
        return Result.success(roomService.getAllRooms());
    }

    @GetMapping("/{id}")
    public Result<?> getRoomById(@PathVariable Integer id) {
        return Result.success(roomService.getRoomById(id));
    }

    @GetMapping("/{id}/seats")
    public Result<?> getSeats(@PathVariable Integer id) {
        return Result.success(roomService.getSeatsByRoomId(id));
    }

    @GetMapping("/{id}/available")
    public Result<?> getAvailableSeats(@PathVariable Integer id,
                                       @RequestParam String date,
                                       @RequestParam Integer startHour,
                                       @RequestParam Integer endHour) {
        LocalDate reserveDate = LocalDate.parse(date);
        return Result.success(roomService.getAvailableSeats(id, reserveDate, startHour, endHour));
    }

    @GetMapping("/{roomId}/seats/{seatId}")
    public Result<?> getSeatById(@PathVariable Integer roomId, @PathVariable Integer seatId) {
        List<Seat> seats = roomService.getSeatsByRoomId(roomId);
        return seats.stream()
                .filter(s -> s.getId().equals(seatId))
                .findFirst()
                .map(Result::success)
                .orElseThrow(() -> new BusinessException(404, "座位不存在"));
    }
}
