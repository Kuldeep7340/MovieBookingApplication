package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.theater;
import com.example.moviebookingapplication2.dto.Theaterdto;
import com.example.moviebookingapplication2.repository.theaterrepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TheaterService {

    @Autowired
    private theaterrepository theaterrepository;

    public theater addTheater(Theaterdto dto) {
        return save(new theater(), dto);
    }

    public List<theater> getTheaterByLocation(String location) {
        List<theater> theaters = theaterrepository.findByTheaterLocation(location);
        if (theaters.isEmpty()) {
            throw new RuntimeException("no theater found for the location " + location);
        }
        return theaters;
    }

    public theater updateTheater(Long id, Theaterdto dto) {
        theater theater = theaterrepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Theater not found with id " + id));
        return save(theater, dto);
    }

    public void deleteTheater(Long id) {
        theaterrepository.deleteById(id);
    }

    private theater save(theater theater, Theaterdto dto) {
        theater.setTheaterName(dto.getTheaterName());
        theater.setTheaterLocation(dto.getTheaterLocation());
        theater.setTheaterCapacity(dto.getTheaterCapacity());
        theater.setTheaterScreenType(dto.getTheaterScreenType());
        return theaterrepository.save(theater);
    }
}