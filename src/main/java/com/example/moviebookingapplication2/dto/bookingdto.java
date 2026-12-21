package com.example.moviebookingapplication2.dto;

import com.example.moviebookingapplication2.Entity.bookingstatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class bookingdto {
    private Integer numberOfSeats;
    private LocalDateTime bookingTime;
    private Double price;
    private bookingstatus bookingStatus;
    private List<String> seatNumbers;
    private Long userId;
    private Long showId;
}