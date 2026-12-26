package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.theater;
import com.example.moviebookingapplication2.dto.Theaterdto;
import com.example.moviebookingapplication2.repository.theaterrepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TheaterService {

    @Autowired private theaterrepository theaterrepository;

    public theater addTheater(Theaterdto dto) {
        return save(new theater(), dto);
    }

    public List<theater> getTheaterByLocation(String location) {
        List<theater> theaters = theaterrepository.findByTheaterLocation(location);
        if (theaters.isEmpty()) throw notFound();
        return theaters;
    }

    public theater updateTheater(Long id, Theaterdto dto) {
        return save(theaterrepository.findById(id).orElseThrow(this::notFound), dto);
    }

    public void deleteTheater(Long id) {
        theaterrepository.delete(theaterrepository.findById(id).orElseThrow(this::notFound));
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "theater not found");
    }

    private theater save(theater theater, Theaterdto dto) {
        theater.setTheaterName(dto.getTheaterName());
        theater.setTheaterLocation(dto.getTheaterLocation());
        theater.setTheaterCapacity(dto.getTheaterCapacity());
        theater.setTheaterScreenType(dto.getTheaterScreenType());
        return theaterrepository.save(theater);
    }
}
