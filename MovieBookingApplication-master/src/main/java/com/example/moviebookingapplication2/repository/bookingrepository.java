package com.example.moviebookingapplication2.repository;

import com.example.moviebookingapplication2.Entity.booking;
import com.example.moviebookingapplication2.Entity.bookingstatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface bookingrepository extends JpaRepository<booking, Long> {
    List<booking> findByUserId(Long userId);

    List<booking> findByShowId(Long showId);

    List<booking> findByBookingStatus(bookingstatus bookingStatus);

    List<booking> findByBookingStatusAndBookingTimeBefore(bookingstatus status, java.time.LocalDateTime time);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from booking b where b.id = :id")
    Optional<booking> findByIdForUpdate(@Param("id") Long id);
}
