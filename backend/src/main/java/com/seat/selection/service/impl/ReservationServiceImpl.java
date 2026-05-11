package com.seat.selection.service.impl;

import com.seat.selection.common.StatusCode;
import com.seat.selection.dto.ReservationRequest;
import com.seat.selection.entity.Reservation;
import com.seat.selection.entity.Room;
import com.seat.selection.entity.Seat;
import com.seat.selection.entity.User;
import com.seat.selection.entity.ViolationRecord;
import com.seat.selection.mapper.ReservationMapper;
import com.seat.selection.mapper.RoomMapper;
import com.seat.selection.mapper.SeatMapper;
import com.seat.selection.mapper.UserMapper;
import com.seat.selection.mapper.ViolationRecordMapper;
import com.seat.selection.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReservationServiceImpl implements ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ViolationRecordMapper violationRecordMapper;

    @Value("${seat.check-in-minutes}")
    private int checkInMinutes;

    @Value("${seat.violation-limit}")
    private int violationLimit;

    @Value("${seat.ban-days}")
    private int banDays;

    @Value("${seat.advance-days}")
    private int advanceDays;

    @Override
    @Transactional
    public Reservation createReservation(Integer userId, ReservationRequest request) {
        validateReservationRequest(userId, request);

        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setSeatId(request.getSeatId());
        reservation.setReserveDate(request.getReserveDate());
        reservation.setStartHour(request.getStartHour());
        reservation.setEndHour(request.getEndHour());
        reservation.setStatus(1);
        reservationMapper.insert(reservation);
        return reservation;
    }

    private void validateReservationRequest(Integer userId, ReservationRequest request) {
        Seat seat = seatMapper.findById(request.getSeatId());
        if (seat == null || seat.getStatus() == 0) {
            throw new BusinessException(StatusCode.SEAT_UNAVAILABLE, "座位不可用");
        }

        Room room = roomMapper.findById(seat.getRoomId());
        if (room.getStatus() == 0) {
            throw new BusinessException(StatusCode.SEAT_UNAVAILABLE, "自习室已关闭");
        }

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        LocalDate maxDate = today.plusDays(advanceDays);

        if (request.getReserveDate().isBefore(today)) {
            throw new BusinessException(StatusCode.BAD_REQUEST, "不能预约过去的时间");
        }
        if (request.getReserveDate().isAfter(maxDate)) {
            throw new BusinessException(StatusCode.BAD_REQUEST, "最多提前" + advanceDays + "天预约");
        }

        if (request.getReserveDate().equals(today)) {
            int currentHour = now.getHour();
            if (request.getStartHour() < currentHour) {
                throw new BusinessException(StatusCode.BAD_REQUEST, "不能预约已经过去的时间段");
            }
            if (request.getStartHour() == currentHour && now.getMinute() >= 15) {
                throw new BusinessException(StatusCode.BAD_REQUEST, "该时间段已经开始，请预约更晚的时间");
            }
        }

        if (request.getStartHour() < room.getOpenTime().getHour() ||
                request.getEndHour() > room.getCloseTime().getHour()) {
            throw new BusinessException(StatusCode.BAD_REQUEST,
                    "预约时间不在自习室开放时间内（" + room.getOpenTime() + "-" + room.getCloseTime() + "）");
        }

        if (request.getStartHour() >= request.getEndHour()) {
            throw new BusinessException(StatusCode.BAD_REQUEST, "结束时间必须大于开始时间");
        }

        User user = userMapper.findById(userId);
        if (user.getBanUntil() != null && user.getBanUntil().isAfter(LocalDateTime.now())) {
            throw new BusinessException(StatusCode.USER_BANNED, "你已被限制预约，解封时间：" + user.getBanUntil());
        }

        int conflictCount = reservationMapper.checkTimeConflict(
                request.getSeatId(), request.getReserveDate(),
                request.getStartHour(), request.getEndHour());
        if (conflictCount > 0) {
            throw new BusinessException(StatusCode.TIME_CONFLICT, "该座位在该时间段已被预约");
        }

        List<Reservation> userReservations = reservationMapper.findByUserIdAndDate(userId, request.getReserveDate());
        for (Reservation r : userReservations) {
            if (r.getStatus() == 1 || r.getStatus() == 2) {
                if (r.getStartHour() < request.getEndHour() && r.getEndHour() > request.getStartHour()) {
                    throw new BusinessException(StatusCode.TIME_CONFLICT, "你在这个时间段已有预约");
                }
            }
        }
    }

    @Override
    @Transactional
    public void cancelReservation(Integer userId, Integer reservationId) {
        Reservation reservation = reservationMapper.findById(reservationId);
        if (reservation == null) {
            throw new BusinessException(StatusCode.NOT_FOUND, "预约不存在");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new BusinessException(StatusCode.FORBIDDEN, "只能取消自己的预约");
        }
        if (reservation.getStatus() != 1) {
            throw new BusinessException(StatusCode.BAD_REQUEST, "当前状态不可取消");
        }
        reservationMapper.cancelReservation(reservationId, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void checkIn(Integer userId, Integer reservationId) {
        Reservation reservation = reservationMapper.findById(reservationId);
        if (reservation == null) {
            throw new BusinessException(StatusCode.NOT_FOUND, "预约不存在");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new BusinessException(StatusCode.FORBIDDEN, "只能签到自己预约");
        }
        if (reservation.getStatus() != 1) {
            throw new BusinessException(StatusCode.BAD_REQUEST, "当前状态不可签到");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deadline = LocalDateTime.of(
                reservation.getReserveDate(),
                LocalTime.of(reservation.getStartHour(), 0)
        ).plusMinutes(checkInMinutes);

        if (now.isAfter(deadline)) {
            reservationMapper.updateStatus(reservationId, 4);
            handleViolation(userId, reservationId, 1, "超时未签到");
            throw new BusinessException(StatusCode.BAD_REQUEST, "签到时间已过，已记为违约");
        }

        reservationMapper.updateCheckInTime(reservationId, now);
    }

    @Override
    public List<Reservation> getUserReservations(Integer userId) {
        return reservationMapper.findByUserId(userId);
    }

    @Override
    public List<Reservation> getAllReservations() {
        return reservationMapper.findAll();
    }

    @Override
    @Transactional
    public void processAutoCheckIn() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deadline = now.minusMinutes(checkInMinutes);

        List<Reservation> pendingList = reservationMapper.findPendingCheckIn(deadline);
        for (Reservation reservation : pendingList) {
            if (reservation.getStatus() == 1) {
                reservationMapper.updateStatus(reservation.getId(), 4);
                handleViolation(reservation.getUserId(), reservation.getId(), 1, "超时未签到（自动处理）");
            }
        }

        List<Reservation> expiredList = reservationMapper.findExpiredReservations(now);
        for (Reservation reservation : expiredList) {
            if (reservation.getStatus() == 2) {
                reservationMapper.updateStatus(reservation.getId(), 3);
            }
        }
    }

    private void handleViolation(Integer userId, Integer reservationId, int type, String remark) {
        ViolationRecord record = new ViolationRecord();
        record.setUserId(userId);
        record.setReservationId(reservationId);
        record.setViolationType(type);
        record.setRemark(remark);
        violationRecordMapper.insert(record);

        User user = userMapper.findById(userId);
        int newCount = user.getViolationCount() + 1;
        userMapper.updateViolationCount(userId, newCount);

        if (newCount >= violationLimit) {
            LocalDateTime banUntil = LocalDateTime.now().plusDays(banDays);
            userMapper.updateBanUntil(userId, banUntil);
            userMapper.updateViolationCount(userId, 0);
        }
    }
}
