package com.example.moviebookingapplication2.dto;

import com.example.moviebookingapplication2.Entity.theater;

public record theaterresponse(Long id, String theaterName, String theaterLocation,
                              Integer theaterCapacity, String theaterScreenType) {
    public static theaterresponse from(theater t) {
        return new theaterresponse(t.getId(), t.getTheaterName(), t.getTheaterLocation(),
                t.getTheaterCapacity(), t.getTheaterScreenType());
    }
}
