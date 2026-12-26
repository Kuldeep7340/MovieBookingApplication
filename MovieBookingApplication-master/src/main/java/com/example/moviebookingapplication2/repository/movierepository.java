package com.example.moviebookingapplication2.repository;

import com.example.moviebookingapplication2.Entity.movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface movierepository extends JpaRepository<movie, Long> {
    List<movie> findByGenre(String genre);

    List<movie> findByLanguage(String language);

    Optional<movie> findByName(String name);
}