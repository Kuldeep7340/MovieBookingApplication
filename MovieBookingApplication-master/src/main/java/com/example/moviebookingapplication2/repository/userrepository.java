package com.example.moviebookingapplication2.repository;

import com.example.moviebookingapplication2.Entity.user;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface userrepository extends JpaRepository<user, Long> {
    Optional<user> findByUsername(String username);
}