
package com.example.moviebookingapplication2.repository;

import com.example.moviebookingapplication2.Entity.movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface movierepository extends JpaRepository<movie, Long> {

    Optional<List<movie>> findByGenre(String genre);

    Optional<List<movie>> findByLanguage(String language);

    Optional<movie> findByName(String name);
}
