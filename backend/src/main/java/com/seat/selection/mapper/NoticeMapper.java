package com.seat.selection.mapper;

import com.seat.selection.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NoticeMapper {
    Notice findById(@Param("id") Integer id);

    List<Notice> findAll();

    List<Notice> findPublished();

    int insert(Notice notice);

    int update(Notice notice);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    int deleteById(@Param("id") Integer id);
}
