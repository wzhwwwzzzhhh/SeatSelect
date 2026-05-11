package com.seat.selection.controller;

import com.seat.selection.common.Result;
import com.seat.selection.common.StatusCode;
import com.seat.selection.entity.Seat;
import com.seat.selection.mapper.SeatMapper;
import com.seat.selection.service.impl.BusinessException;
import com.seat.selection.util.QrCodeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/qrcode")
public class QrCodeController {

    @Autowired
    private QrCodeUtil qrCodeUtil;

    @Autowired
    private SeatMapper seatMapper;

    @GetMapping("/seat/{seatId}")
    public Result<?> getSeatQrCode(@PathVariable Integer seatId) {
        Seat seat = seatMapper.findById(seatId);
        if (seat == null) {
            throw new BusinessException(StatusCode.NOT_FOUND, "座位不存在");
        }
        String content = seat.getQrCode() != null ? seat.getQrCode() : "seat://" + seatId;
        String base64 = qrCodeUtil.generateBase64(content);
        Map<String, Object> result = new HashMap<>();
        result.put("seatId", seatId);
        result.put("seatNumber", seat.getSeatNumber());
        result.put("qrCode", content);
        result.put("qrImage", base64);
        return Result.success(result);
    }
}
