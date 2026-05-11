package com.seat.selection.controller;

import com.seat.selection.common.Result;
import com.seat.selection.mapper.NoticeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {

    @Autowired
    private NoticeMapper noticeMapper;

    @GetMapping
    public Result<?> getPublishedNotices() {
        return Result.success(noticeMapper.findPublished());
    }
}
