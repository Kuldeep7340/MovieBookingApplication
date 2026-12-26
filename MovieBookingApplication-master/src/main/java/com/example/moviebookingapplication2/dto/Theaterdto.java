package com.example.moviebookingapplication2.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
public class Theaterdto {
    @NotBlank private String theaterName;
    @NotBlank private String theaterLocation;
    @NotNull @Positive @Max(1000) private Integer theaterCapacity;
    @NotBlank private String theaterScreenType;
}
