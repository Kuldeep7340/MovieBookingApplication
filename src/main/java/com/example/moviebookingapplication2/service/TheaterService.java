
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

    // Add Theater
    public theater addTheater(Theaterdto theaterdto) {

        theater theater = new theater();

        theater.setTheaterName(theaterdto.getTheaterName());
        theater.setTheaterLocation(theaterdto.getTheaterLocation());
        theater.setTheaterCapicity(theaterdto.getTheaterCapacity());
        theater.setTheaterScreenType(theaterdto.getTheaterScreenType());

        return theaterrepository.save(theater);
    }

    // Get Theater By Location
    public List<theater> getTheaterByLocation(String location) {

        return theaterrepository.findByTheaterLocation(location);
    }

    // Update Theater
    public theater updateTheater(Long id, Theaterdto theaterdto) {

        theater theater = theaterrepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Theater not found with id " + id));

        theater.setTheaterName(theaterdto.getTheaterName());
        theater.setTheaterLocation(theaterdto.getTheaterLocation());
        theater.setTheaterCapicity(theaterdto.getTheaterCapacity());
        theater.setTheaterScreenType(theaterdto.getTheaterScreenType());

        return theaterrepository.save(theater);
    }

    // Delete Theater
    public void deleteTheater(Long id) {

        if (!theaterrepository.existsById(id)) {
            throw new RuntimeException("Theater not found with id " + id);
        }

        theaterrepository.deleteById(id);
    }
}
