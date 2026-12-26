package com.example.moviebookingapplication2.repository;

import com.example.moviebookingapplication2.Entity.show;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface showrepository extends JpaRepository<show, Long> {
    List<show> findByMovieId(Long movieId);

    List<show> findByTheaterId(Long theaterId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from show s where s.id = :id")
    Optional<show> findByIdForUpdate(@Param("id") Long id);
}