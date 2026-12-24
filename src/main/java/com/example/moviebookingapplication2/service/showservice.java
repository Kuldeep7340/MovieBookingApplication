package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.*;
import com.example.moviebookingapplication2.dto.showdto;
import com.example.moviebookingapplication2.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class showservice {

    @Autowired private showrepository showrepository;
    @Autowired private movierepository movierepository;
    @Autowired private theaterrepository theaterrepository;
    @Autowired private bookingrepository bookingrepository;
    @Autowired private showseatrepository showseatrepository;

    @Transactional
    public show createshow(showdto dto) {
        show saved = save(new show(), dto);
        createSeats(saved);
        return saved;
    }

    public List<show> getallShow() {
        return showrepository.findAll();
    }

    public List<show> getshowsBymovie(Long movieId) {
        return notEmpty(showrepository.findByMovieId(movieId));
    }

    public List<show> getshowsBytheater(Long theaterId) {
        return notEmpty(showrepository.findByTheaterId(theaterId));
    }

    @Transactional
    public show updateshow(Long id, showdto dto) {
        show show = showrepository.findById(id).orElseThrow(() -> notFound("show"));
        boolean theaterChanged = !show.getTheater().getId().equals(dto.getTheaterId());
        if (theaterChanged) {
            requireNoBookings(id);
            showseatrepository.deleteAll(showseatrepository.findByShowId(id));
            showseatrepository.flush();
        }
        show saved = save(show, dto);
        if (theaterChanged) createSeats(saved);
        return saved;
    }

    @Transactional
    public void deleteshow(Long id) {
        show show = showrepository.findById(id).orElseThrow(() -> notFound("show"));
        requireNoBookings(id);
        showseatrepository.deleteAll(showseatrepository.findByShowId(id));
        showseatrepository.flush();
        showrepository.delete(show);
    }

    // 10 seats per row: A1..A10, B1..B10 ...
    private void createSeats(show show) {
        List<showseat> seats = new ArrayList<>();
        for (int i = 0; i < show.getTheater().getTheaterCapacity(); i++) {
            showseat seat = new showseat();
            seat.setShow(show);
            seat.setSeatNumber(rowName(i / 10) + (i % 10 + 1));
            seats.add(seat);
        }
        showseatrepository.saveAll(seats);
    }

    // 0=A ... 25=Z, 26=AA
    private String rowName(int row) {
        String letter = String.valueOf((char) ('A' + row % 26));
        return row < 26 ? letter : rowName(row / 26 - 1) + letter;
    }

    private void requireNoBookings(Long showId) {
        if (!bookingrepository.findByShowId(showId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "show has bookings");
        }
    }

    private List<show> notEmpty(List<show> shows) {
        if (shows.isEmpty()) throw notFound("show");
        return shows;
    }

    private ResponseStatusException notFound(String what) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " not found");
    }

    private show save(show show, showdto dto) {
        show.setMovie(movierepository.findById(dto.getMovieId()).orElseThrow(() -> notFound("movie")));
        show.setTheater(theaterrepository.findById(dto.getTheaterId()).orElseThrow(() -> notFound("theater")));
        show.setShowTime(dto.getShowTime());
        show.setPrice(dto.getPrice());
        return showrepository.save(show);
    }
}
