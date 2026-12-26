package com.example.moviebookingapplication2.dto;

import com.example.moviebookingapplication2.Entity.movie;
import java.time.LocalDate;

public record movieresponse(Long id, String name, String description, String genre,
                            Integer duration, LocalDate releaseDate, String language) {
    public static movieresponse from(movie m) {
        return new movieresponse(m.getId(), m.getName(), m.getDescription(), m.getGenre(),
                m.getDuration(), m.getReleaseDate(), m.getLanguage());
    }
}
