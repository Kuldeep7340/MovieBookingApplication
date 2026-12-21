package com.example.moviebookingapplication2.repository;

import com.example.moviebookingapplication2.Entity.show;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface showrepository extends JpaRepository<show, Long> {
    List<show> findByMovieId(Long movieId);

    List<show> findByTheaterId(Long theaterId);
}