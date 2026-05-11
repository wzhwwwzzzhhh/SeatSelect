package com.seat.selection.mapper;

import com.seat.selection.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ReservationMapper {
    Reservation findById(@Param("id") Integer id);

    List<Reservation> findByUserId(@Param("userId") Integer userId);

    List<Reservation> findByUserIdAndDate(@Param("userId") Integer userId, @Param("reserveDate") LocalDate reserveDate);

    List<Reservation> findBySeatIdAndDate(@Param("seatId") Integer seatId, @Param("reserveDate") LocalDate reserveDate);

    List<Reservation> findPendingCheckIn(@Param("deadline") LocalDateTime deadline);

    List<Reservation> findExpiredReservations(@Param("currentTime") LocalDateTime currentTime);

    List<Reservation> findAll();

    int insert(Reservation reservation);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    int updateCheckInTime(@Param("id") Integer id, @Param("checkInTime") LocalDateTime checkInTime);

    int cancelReservation(@Param("id") Integer id, @Param("cancelTime") LocalDateTime cancelTime);

    int checkTimeConflict(@Param("seatId") Integer seatId,
                          @Param("reserveDate") LocalDate reserveDate,
                          @Param("startHour") Integer startHour,
                          @Param("endHour") Integer endHour);
}
