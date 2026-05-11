package com.seat.selection.mapper;

import com.seat.selection.entity.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RoomMapper {
    Room findById(@Param("id") Integer id);

    List<Room> findAll();

    List<Room> findByBuilding(@Param("building") String building);

    int insert(Room room);

    int update(Room room);

    int deleteById(@Param("id") Integer id);

    int updateTotalSeats(@Param("id") Integer id, @Param("totalSeats") Integer totalSeats);
}
