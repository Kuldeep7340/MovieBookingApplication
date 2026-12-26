package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.movie;
import com.example.moviebookingapplication2.dto.moviedto;
import com.example.moviebookingapplication2.repository.movierepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class movieservice {

    @Autowired private movierepository movierepository;

    public movie addMovie(moviedto dto) {
        return save(new movie(), dto);
    }

    public List<movie> getAllMovies() {
        return movierepository.findAll();
    }

    public List<movie> getMoviesByGenre(String genre) {
        return notEmpty(movierepository.findByGenre(genre));
    }

    public List<movie> getMoviesByLanguage(String language) {
        return notEmpty(movierepository.findByLanguage(language));
    }

    public movie getMovieByTitle(String title) {
        return movierepository.findByName(title).orElseThrow(this::notFound);
    }

    public movie updateMovie(Long id, moviedto dto) {
        return save(movierepository.findById(id).orElseThrow(this::notFound), dto);
    }

    public void deleteMovie(Long id) {
        movierepository.delete(movierepository.findById(id).orElseThrow(this::notFound));
    }

    private List<movie> notEmpty(List<movie> movies) {
        if (movies.isEmpty()) throw notFound();
        return movies;
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "movie not found");
    }

    private movie save(movie movie, moviedto dto) {
        movie.setName(dto.getName());
        movie.setDescription(dto.getDescription());
        movie.setGenre(dto.getGenre());
        movie.setReleaseDate(dto.getReleaseDate());
        movie.setDuration(dto.getDuration());
        movie.setLanguage(dto.getLanguage());
        return movierepository.save(movie);
    }
}
