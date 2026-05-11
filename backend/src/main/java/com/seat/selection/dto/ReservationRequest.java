package com.seat.selection.dto;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

public class ReservationRequest {
    @NotNull(message = "座位ID不能为空")
    private Integer seatId;

    @NotNull(message = "预约日期不能为空")
    private LocalDate reserveDate;

    @NotNull(message = "开始小时不能为空")
    private Integer startHour;

    @NotNull(message = "结束小时不能为空")
    private Integer endHour;

    public Integer getSeatId() {
        return seatId;
    }

    public void setSeatId(Integer seatId) {
        this.seatId = seatId;
    }

    public LocalDate getReserveDate() {
        return reserveDate;
    }

    public void setReserveDate(LocalDate reserveDate) {
        this.reserveDate = reserveDate;
    }

    public Integer getStartHour() {
        return startHour;
    }

    public void setStartHour(Integer startHour) {
        this.startHour = startHour;
    }

    public Integer getEndHour() {
        return endHour;
    }

    public void setEndHour(Integer endHour) {
        this.endHour = endHour;
    }
}
