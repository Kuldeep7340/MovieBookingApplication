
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

    // Add Movie
    public movie addMovie(moviedto moviedto) {

        movie movie = new movie();

        movie.setName(moviedto.getName());
        movie.setDescription(moviedto.getDescription());
        movie.setGenre(moviedto.getGenre());
        movie.setReleaseDate(moviedto.getReleaseDate());
        movie.setDuration(moviedto.getDuration());
        movie.setLanguage(moviedto.getLanguage());

        return movierepository.save(movie);
    }

    // Get All Movies
    public List<movie> getAllMovies() {
        return movierepository.findAll();
    }

    // Get Movies By Genre
    public List<movie> getMoviesByGenre(String genre) {

        return movierepository.findByGenre(genre)
                .orElseThrow(() ->
                        new RuntimeException("No movies found for genre " + genre));
    }

    // Get Movies By Language
    public List<movie> getMoviesByLanguage(String language) {

        return movierepository.findByLanguage(language)
                .orElseThrow(() ->
                        new RuntimeException("No movies found for language " + language));
    }

    // Get Movie By Title
    public movie getMovieByTitle(String title) {

        return movierepository.findByName(title)
                .orElseThrow(() ->
                        new RuntimeException("No movie found for title " + title));
    }

    // Update Movie
    public movie updateMovie(Long id, moviedto moviedto) {

        movie movie = movierepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("No movie found for id " + id));

        movie.setName(moviedto.getName());
        movie.setDescription(moviedto.getDescription());
        movie.setGenre(moviedto.getGenre());
        movie.setReleaseDate(moviedto.getReleaseDate());
        movie.setDuration(moviedto.getDuration());
        movie.setLanguage(moviedto.getLanguage());

        return movierepository.save(movie);
    }

    // Delete Movie
    public void deleteMovie(Long id) {
        movierepository.deleteById(id);
    }
}
