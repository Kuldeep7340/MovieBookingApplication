package com.example.moviebookingapplication2.controller;

import com.example.moviebookingapplication2.service.TheaterService;
import com.example.moviebookingapplication2.dto.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/theater")
public class TheaterController {

    @Autowired private TheaterService service;

    @PostMapping("/addTheater")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<theaterresponse> addTheater(@Valid @RequestBody Theaterdto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(theaterresponse.from(service.addTheater(dto)));
    }

    @GetMapping("/gettheaterlocation")
    public List<theaterresponse> getTheaterByLocation(@RequestParam("location") String location) {
        return service.getTheaterByLocation(location).stream().map(theaterresponse::from).toList();
    }

    @PutMapping("/updateTheater/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public theaterresponse updateTheater(@PathVariable("id") Long id, @Valid @RequestBody Theaterdto dto) {
        return theaterresponse.from(service.updateTheater(id, dto));
    }

    @DeleteMapping("/deletetheater/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTheater(@PathVariable("id") Long id) {
        service.deleteTheater(id);
        return ResponseEntity.noContent().build();
    }
}
