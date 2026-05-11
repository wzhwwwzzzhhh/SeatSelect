package com.seat.selection;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.seat.selection.mapper")
public class SeatSelectionApplication {

    public static void main(String[] args) {
        SpringApplication.run(SeatSelectionApplication.class, args);
    }
}
