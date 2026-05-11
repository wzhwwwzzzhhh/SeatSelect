package com.seat.selection.task;

import com.seat.selection.service.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReservationTask {

    private static final Logger log = LoggerFactory.getLogger(ReservationTask.class);

    @Autowired
    private ReservationService reservationService;

    @Scheduled(fixedRate = 60000)
    public void processAutoCheckIn() {
        try {
            reservationService.processAutoCheckIn();
        } catch (Exception e) {
            log.error("自动处理签到任务出错", e);
        }
    }
}
