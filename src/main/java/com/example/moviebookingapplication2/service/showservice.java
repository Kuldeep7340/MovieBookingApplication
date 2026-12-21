package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.movie;
import com.example.moviebookingapplication2.Entity.show;
import com.example.moviebookingapplication2.Entity.theater;
import com.example.moviebookingapplication2.dto.showdto;
import com.example.moviebookingapplication2.repository.movierepository;
import com.example.moviebookingapplication2.repository.showrepository;
import com.example.moviebookingapplication2.repository.theaterrepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class showservice {

    @Autowired
    private showrepository showrepository;

    @Autowired
    private movierepository movierepository;

    @Autowired
    private theaterrepository theaterrepository;

    public show createshow(showdto dto) {
        return save(new show(), dto);
    }

    public List<show> getallShow() {
        return showrepository.findAll();
    }

    public List<show> getshowsBymovie(Long movieId) {
        List<show> shows = showrepository.findByMovieId(movieId);
        if (shows.isEmpty()) {
            throw new RuntimeException("no show available for the movie");
        }
        return shows;
    }

    public List<show> getshowsBytheater(Long theaterId) {
        List<show> shows = showrepository.findByTheaterId(theaterId);
        if (shows.isEmpty()) {
            throw new RuntimeException("no show available for the theater");
        }
        return shows;
    }

    public show updateshow(Long id, showdto dto) {
        show show = showrepository.findById(id)
                .orElseThrow(() -> new RuntimeException("no show available for id " + id));
        return save(show, dto);
    }

    @Transactional
    public void deleteshow(Long id) {
        show show = showrepository.findById(id)
                .orElseThrow(() -> new RuntimeException("no show available for the id " + id));
        if (!show.getBookings().isEmpty()) {
            throw new RuntimeException("can't delete show with existing bookings " + id);
        }
        showrepository.delete(show);
    }

    private show save(show show, showdto dto) {
        movie movie = movierepository.findById(dto.getMovieId())
                .orElseThrow(() -> new RuntimeException("no movie found for id " + dto.getMovieId()));
        theater theater = theaterrepository.findById(dto.getTheaterId())
                .orElseThrow(() -> new RuntimeException("no theater found for id " + dto.getTheaterId()));
        show.setShowTime(dto.getShowTime());
        show.setPrice(dto.getPrice());
        show.setMovie(movie);
        show.setTheater(theater);
        return showrepository.save(show);
    }
}