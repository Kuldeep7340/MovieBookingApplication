package com.example.moviebookingapplication2.dto;

import com.example.moviebookingapplication2.Entity.booking;
import com.example.moviebookingapplication2.Entity.bookingstatus;
import java.time.LocalDateTime;
import java.util.List;

public record bookingresponse(Long id, Integer numberOfSeats, List<String> seatNumbers, Double price,
                              bookingstatus bookingStatus, LocalDateTime bookingTime,
                              Long userId, Long showId, String movieName, LocalDateTime showTime) {
    public static bookingresponse from(booking b) {
        return new bookingresponse(b.getId(), b.getNumberOfSeats(), List.copyOf(b.getSeatNumbers()),
                b.getPrice(), b.getBookingStatus(), b.getBookingTime(), b.getUser().getId(),
                b.getShow().getId(), b.getShow().getMovie().getName(), b.getShow().getShowTime());
    }
}
