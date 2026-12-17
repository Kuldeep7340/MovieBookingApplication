
package com.example.moviebookingapplication2.repository;

import com.example.moviebookingapplication2.Entity.theater;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface theaterrepository extends JpaRepository<theater, Long> {

    List<theater> findByTheaterLocation(String location);

}
