package com.example.moviebookingapplication2.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Data
public class moviedto {
    @NotBlank private String name;
    @Size(max = 255) private String description;
    @NotBlank private String genre;
    @NotNull @Positive private Integer duration;
    @NotNull private LocalDate releaseDate;
    @NotBlank private String language;
}
