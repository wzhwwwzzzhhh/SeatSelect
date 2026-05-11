package com.seat.selection.mapper;

import com.seat.selection.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    User findById(@Param("id") Integer id);

    User findByUsername(@Param("username") String username);

    User findByPhone(@Param("phone") String phone);

    List<User> findAll();

    int insert(User user);

    int update(User user);

    int updateViolationCount(@Param("id") Integer id, @Param("violationCount") Integer violationCount);

    int updateBanUntil(@Param("id") Integer id, @Param("banUntil") java.time.LocalDateTime banUntil);

    int updatePassword(@Param("id") Integer id, @Param("password") String password);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);
}
