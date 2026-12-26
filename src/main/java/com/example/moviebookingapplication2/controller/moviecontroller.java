package com.example.moviebookingapplication2.controller;

import com.example.moviebookingapplication2.service.movieservice;
import com.example.moviebookingapplication2.dto.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class moviecontroller {

    @Autowired private movieservice service;

    @PostMapping("/addmovie")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<movieresponse> addMovie(@Valid @RequestBody moviedto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movieresponse.from(service.addMovie(dto)));
    }

    @GetMapping("/getAllMovies")
    public List<movieresponse> getAllMovies() {
        return service.getAllMovies().stream().map(movieresponse::from).toList();
    }

    @GetMapping("/getMoviesByGenre")
    public List<movieresponse> getMoviesByGenre(@RequestParam("genre") String genre) {
        return service.getMoviesByGenre(genre).stream().map(movieresponse::from).toList();
    }

    @GetMapping("/getMoviesByLanguage")
    public List<movieresponse> getMoviesByLanguage(@RequestParam("language") String language) {
        return service.getMoviesByLanguage(language).stream().map(movieresponse::from).toList();
    }

    @GetMapping("/getMoviesByTitle")
    public movieresponse getMoviesByTitle(@RequestParam("title") String title) {
        return movieresponse.from(service.getMovieByTitle(title));
    }

    @PutMapping("/updatemovie/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public movieresponse updateMovies(@PathVariable("id") Long id, @Valid @RequestBody moviedto dto) {
        return movieresponse.from(service.updateMovie(id, dto));
    }

    @DeleteMapping("/deleteMovie/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteMovie(@PathVariable("id") Long id) {
        service.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }
}
