package com.seat.selection.controller;

import com.seat.selection.common.Result;
import com.seat.selection.dto.ReservationRequest;
import com.seat.selection.service.ReservationService;
import com.seat.selection.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @PostMapping
    public Result<?> createReservation(@Valid @RequestBody ReservationRequest request) {
        Integer userId = SecurityUtil.getCurrentUserId();
        return Result.created(reservationService.createReservation(userId, request));
    }

    @GetMapping
    public Result<?> getMyReservations() {
        Integer userId = SecurityUtil.getCurrentUserId();
        return Result.success(reservationService.getUserReservations(userId));
    }

    @PostMapping("/{id}/cancel")
    public Result<?> cancelReservation(@PathVariable Integer id) {
        Integer userId = SecurityUtil.getCurrentUserId();
        reservationService.cancelReservation(userId, id);
        return Result.success();
    }

    @PostMapping("/{id}/checkin")
    public Result<?> checkIn(@PathVariable Integer id) {
        Integer userId = SecurityUtil.getCurrentUserId();
        reservationService.checkIn(userId, id);
        return Result.success();
    }
}
