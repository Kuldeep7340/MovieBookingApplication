package com.example.moviebookingapplication2.dto;

import lombok.Data;

import java.util.List;

@Data
public class bookingdto {
    private Integer numberOfSeats;
    private List<String> seatNumbers;
    private Long showId;
}