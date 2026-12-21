package com.example.moviebookingapplication2.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class showdto {
    private LocalDateTime showTime;
    private Double price;
    private Long movieId;
    private Long theaterId;
}