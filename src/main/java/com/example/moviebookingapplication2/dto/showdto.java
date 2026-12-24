package com.example.moviebookingapplication2.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
public class showdto {
    @NotNull @Future private LocalDateTime showTime;
    @NotNull @Positive private Double price;
    @NotNull @Positive private Long movieId;
    @NotNull @Positive private Long theaterId;
}
