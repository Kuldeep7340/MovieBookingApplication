package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.bookingstatus;
import com.example.moviebookingapplication2.repository.bookingrepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;

@Configuration
@EnableScheduling
public class BookingExpiryJob {

    @Autowired private bookingrepository bookingrepository;
    @Autowired private bookingservice bookingservice;

    // PENDING booking 10 minute baad cancel, seat free
    @Scheduled(fixedDelay = 60_000)
    public void releaseExpiredHolds() {
        bookingrepository.findByBookingStatusAndBookingTimeBefore(
                        bookingstatus.PENDING, LocalDateTime.now().minusMinutes(10))
                .forEach(b -> bookingservice.expirebooking(b.getId()));
    }
}
