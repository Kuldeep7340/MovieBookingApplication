
package com.example.moviebookingapplication2.controller;

import com.example.moviebookingapplication2.Entity.movie;
import com.example.moviebookingapplication2.dto.moviedto;
import com.example.moviebookingapplication2.service.movieservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class moviecontroller {

    @Autowired
    private movieservice movieservice;

    // Add Movie
    @PostMapping("/addmovie")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<movie> addMovie(@RequestBody moviedto moviedto) {
        return ResponseEntity.ok(movieservice.addMovie(moviedto));
    }

    // Get All Movies
    @GetMapping("/getAllMovies")
    public ResponseEntity<List<movie>> getAllMovies() {
        return ResponseEntity.ok(movieservice.getAllMovies());
    }

    // Get Movies By Genre
    @GetMapping("/getMoviesByGenre")
    public ResponseEntity<List<movie>> getMoviesByGenre(
            @RequestParam String genre) {
        return ResponseEntity.ok(movieservice.getMoviesByGenre(genre));
    }

    // Get Movies By Language
    @GetMapping("/getMoviesByLanguage")
    public ResponseEntity<List<movie>> getMoviesByLanguage(
            @RequestParam String language) {
        return ResponseEntity.ok(movieservice.getMoviesByLanguage(language));
    }

    // Get Movie By Title
    @GetMapping("/getMoviesByTitle")
    public ResponseEntity<movie> getMoviesByTitle(
            @RequestParam String title) {
        return ResponseEntity.ok(movieservice.getMovieByTitle(title));
    }

    // Update Movie
    @PutMapping("/updatemovie/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<movie> updateMovies(
            @PathVariable Long id,
            @RequestBody moviedto moviedto) {
        return ResponseEntity.ok(movieservice.updateMovie(id, moviedto));
    }

    // Delete Movie
    @DeleteMapping("/deleteMovie/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        movieservice.deleteMovie(id);
        return ResponseEntity.ok().build();
    }
}
