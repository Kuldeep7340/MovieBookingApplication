package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.show;
import com.example.moviebookingapplication2.dto.showdto;
import com.example.moviebookingapplication2.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class showservice {

    @Autowired private showrepository showrepository;
    @Autowired private movierepository movierepository;
    @Autowired private theaterrepository theaterrepository;
    @Autowired private bookingrepository bookingrepository;

    public show createshow(showdto dto) {
        return save(new show(), dto);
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

    public show updateshow(Long id, showdto dto) {
        return save(showrepository.findById(id).orElseThrow(() -> notFound("show")), dto);
    }

    @Transactional
    public void deleteshow(Long id) {
        show show = showrepository.findById(id).orElseThrow(() -> notFound("show"));
        if (!bookingrepository.findByShowId(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "show has bookings");
        }
        showrepository.delete(show);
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
