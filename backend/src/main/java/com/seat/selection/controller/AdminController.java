package com.seat.selection.controller;

import com.seat.selection.common.Result;
import com.seat.selection.common.StatusCode;
import com.seat.selection.entity.Room;
import com.seat.selection.entity.Seat;
import com.seat.selection.entity.User;
import com.seat.selection.mapper.UserMapper;
import com.seat.selection.service.ReservationService;
import com.seat.selection.service.RoomService;
import com.seat.selection.service.UserService;
import com.seat.selection.service.impl.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private RoomService roomService;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/users")
    public Result<?> getAllUsers() {
        List<User> users = userMapper.findAll();
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }

    @PutMapping("/users/{id}/status")
    public Result<?> toggleUserStatus(@PathVariable Integer id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.success();
    }

    @PostMapping("/rooms")
    public Result<?> createRoom(@RequestBody Room room) {
        return Result.created(roomService.createRoom(room));
    }

    @PutMapping("/rooms")
    public Result<?> updateRoom(@RequestBody Room room) {
        return Result.success(roomService.updateRoom(room));
    }

    @PutMapping("/rooms/{id}/status")
    public Result<?> toggleRoomStatus(@PathVariable Integer id, @RequestParam Integer status) {
        Room room = roomService.getRoomById(id);
        room.setStatus(status);
        roomService.updateRoom(room);
        return Result.success();
    }

    @DeleteMapping("/rooms/{id}")
    public Result<?> deleteRoom(@PathVariable Integer id) {
        roomService.deleteRoom(id);
        return Result.success();
    }

    @DeleteMapping("/seats/{id}")
    public Result<?> deleteSeat(@PathVariable Integer id) {
        roomService.deleteSeat(id);
        return Result.success();
    }

    @PutMapping("/users/{id}/reset-violation")
    public Result<?> resetUserViolation(@PathVariable Integer id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException(StatusCode.NOT_FOUND, "用户不存在");
        }
        userMapper.updateViolationCount(id, 0);
        userMapper.updateBanUntil(id, null);
        return Result.success();
    }

    @PostMapping("/users/admin")
    public Result<?> createAdmin(@RequestBody User user) {
        User existing = userMapper.findByUsername(user.getUsername());
        if (existing != null) {
            throw new BusinessException(StatusCode.USER_EXIST, "用户名已存在");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(1);
        userMapper.insert(user);
        user.setPassword(null);
        return Result.created(user);
    }

    @PostMapping("/seats")
    public Result<?> createSeat(@RequestBody Seat seat) {
        return Result.created(roomService.createSeat(seat));
    }

    @PutMapping("/seats")
    public Result<?> updateSeat(@RequestBody Seat seat) {
        return Result.success(roomService.updateSeat(seat));
    }

    @PutMapping("/seats/{id}/status")
    public Result<?> toggleSeatStatus(@PathVariable Integer id, @RequestParam Integer status) {
        roomService.toggleSeatStatus(id, status);
        return Result.success();
    }

    @GetMapping("/reservations")
    public Result<?> getAllReservations() {
        return Result.success(reservationService.getAllReservations());
    }
}
