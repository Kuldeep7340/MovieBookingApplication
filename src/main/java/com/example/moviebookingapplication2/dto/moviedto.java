package com.example.moviebookingapplication2.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class moviedto {
    private String name;
    private String description;
    private String genre;
    private Integer duration;
    private LocalDate releaseDate;
    private String language;
}
