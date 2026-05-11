package com.seat.selection.mapper;

import com.seat.selection.entity.ViolationRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ViolationRecordMapper {
    ViolationRecord findById(@Param("id") Integer id);

    List<ViolationRecord> findByUserId(@Param("userId") Integer userId);

    int insert(ViolationRecord violationRecord);
}
