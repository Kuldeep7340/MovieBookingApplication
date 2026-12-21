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

    @PostMapping("/addmovie")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<movie> addMovie(@RequestBody moviedto dto) {
        return ResponseEntity.ok(movieservice.addMovie(dto));
    }

    @GetMapping("/getAllMovies")
    public ResponseEntity<List<movie>> getAllMovies() {
        return ResponseEntity.ok(movieservice.getAllMovies());
    }

    @GetMapping("/getMoviesByGenre")
    public ResponseEntity<List<movie>> getMoviesByGenre(@RequestParam("genre") String genre) {
        return ResponseEntity.ok(movieservice.getMoviesByGenre(genre));
    }

    @GetMapping("/getMoviesByLanguage")
    public ResponseEntity<List<movie>> getMoviesByLanguage(@RequestParam("language") String language) {
        return ResponseEntity.ok(movieservice.getMoviesByLanguage(language));
    }

    @GetMapping("/getMoviesByTitle")
    public ResponseEntity<movie> getMoviesByTitle(@RequestParam("title") String title) {
        return ResponseEntity.ok(movieservice.getMovieByTitle(title));
    }

    @PutMapping("/updatemovie/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<movie> updateMovies(@PathVariable("id") Long id, @RequestBody moviedto dto) {
        return ResponseEntity.ok(movieservice.updateMovie(id, dto));
    }

    @DeleteMapping("/deleteMovie/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteMovie(@PathVariable("id") Long id) {
        movieservice.deleteMovie(id);
        return ResponseEntity.ok().build();
    }
}