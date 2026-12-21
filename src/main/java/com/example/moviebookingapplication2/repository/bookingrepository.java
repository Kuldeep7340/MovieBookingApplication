package com.example.moviebookingapplication2.repository;

import com.example.moviebookingapplication2.Entity.booking;
import com.example.moviebookingapplication2.Entity.bookingstatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface bookingrepository extends JpaRepository<booking, Long> {
    List<booking> findByUserId(Long userId);

    List<booking> findByShowId(Long showId);

    List<booking> findByBookingStatus(bookingstatus bookingStatus);
}