package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.theater;
import com.example.moviebookingapplication2.repository.theaterrepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TheaterService {
    @Autowired
    private theaterrepository theaterrepository;

    public Theater addTheater(theaterdto theaterdto)
        theater theater = new theater();

    theater.setTheaterName(theaterdto,getTheaterName());
    theater.setTheaterLocation(theaterdto.getTheaterLocation());
    theater.setTheaterCapicity(theaterdto.getTheaterCapacity());
    theater.setTheaterScreenType(theaterdto.gettheaterScreenType());

    return theaterrepository.savetheater);

}

public List<theater> getTheatersByLocation(String location){
     Optional<List<theater>>listoftheaterBox theaterrepository.findByLocation(location);

}
