package com.example.moviebookingapplication2.repository;

import com.example.moviebookingapplication2.Entity.theater;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface theaterrepository extends JpaRepository<theater,Long> {
Optional<List<theater>> findByLocation(String location);
