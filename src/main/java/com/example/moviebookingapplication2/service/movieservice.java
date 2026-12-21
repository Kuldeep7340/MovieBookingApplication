package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.movie;
import com.example.moviebookingapplication2.dto.moviedto;
import com.example.moviebookingapplication2.repository.movierepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class movieservice {

    @Autowired
    private movierepository movierepository;

    public movie addMovie(moviedto dto) {
        return save(new movie(), dto);
    }

    public List<movie> getAllMovies() {
        return movierepository.findAll();
    }

    public List<movie> getMoviesByGenre(String genre) {
        List<movie> movies = movierepository.findByGenre(genre);
        if (movies.isEmpty()) {
            throw new RuntimeException("No movies found for genre " + genre);
        }
        return movies;
    }

    public List<movie> getMoviesByLanguage(String language) {
        List<movie> movies = movierepository.findByLanguage(language);
        if (movies.isEmpty()) {
            throw new RuntimeException("No movies found for language " + language);
        }
        return movies;
    }

    public movie getMovieByTitle(String title) {
        return movierepository.findByName(title)
                .orElseThrow(() -> new RuntimeException("No movie found for title " + title));
    }

    public movie updateMovie(Long id, moviedto dto) {
        movie movie = movierepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No movie found for id " + id));
        return save(movie, dto);
    }

    public void deleteMovie(Long id) {
        movierepository.deleteById(id);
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