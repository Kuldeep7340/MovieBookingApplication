package com.example.moviebookingapplication2.dto;

import com.example.moviebookingapplication2.Entity.show;
import java.time.LocalDateTime;

public record showresponse(Long id, LocalDateTime showTime, Double price,
                           movieresponse movie, theaterresponse theater) {
    public static showresponse from(show s) {
        return new showresponse(s.getId(), s.getShowTime(), s.getPrice(),
                movieresponse.from(s.getMovie()), theaterresponse.from(s.getTheater()));
    }
}
