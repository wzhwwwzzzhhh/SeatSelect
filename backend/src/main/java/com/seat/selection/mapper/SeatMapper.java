package com.seat.selection.mapper;

import com.seat.selection.entity.Seat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SeatMapper {
    Seat findById(@Param("id") Integer id);

    List<Seat> findByRoomId(@Param("roomId") Integer roomId);

    List<Seat> findAvailableByRoomIdAndDate(@Param("roomId") Integer roomId,
                                            @Param("reserveDate") java.time.LocalDate reserveDate,
                                            @Param("startHour") Integer startHour,
                                            @Param("endHour") Integer endHour);

    int insert(Seat seat);

    int batchInsert(@Param("list") List<Seat> seats);

    int update(Seat seat);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    int deleteById(@Param("id") Integer id);

    int deleteByRoomId(@Param("roomId") Integer roomId);

    int countByRoomId(@Param("roomId") Integer roomId);
}
