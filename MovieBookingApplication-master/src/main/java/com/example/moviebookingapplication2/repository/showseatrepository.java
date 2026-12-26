package com.example.moviebookingapplication2.repository;

import com.example.moviebookingapplication2.Entity.showseat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface showseatrepository extends JpaRepository<showseat, Long> {
    List<showseat> findByShowId(Long showId);

    List<showseat> findByBookingId(Long bookingId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from showseat s where s.show.id = :showId and s.seatNumber in :seats order by s.id")
    List<showseat> lockSeats(@Param("showId") Long showId, @Param("seats") List<String> seats);
}
