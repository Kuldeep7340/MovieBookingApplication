
package com.example.moviebookingapplication2.controller;

import com.example.moviebookingapplication2.Entity.theater;
import com.example.moviebookingapplication2.dto.Theaterdto;
import com.example.moviebookingapplication2.service.TheaterService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theater")
public class TheaterController {

    @Autowired
    private TheaterService theaterService;

    // Add Theater
    @PostMapping("/addTheater")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<theater> addTheater(
            @RequestBody Theaterdto theaterdto) {

        return ResponseEntity.ok(theaterService.addTheater(theaterdto));
    }

    // Get Theater By Location
    @GetMapping("/gettheaterlocation")
    public ResponseEntity<List<theater>> getTheaterByLocation(
            @RequestParam String location) {

        return ResponseEntity.ok(
                theaterService.getTheaterByLocation(location));
    }

    // Update Theater
    @PutMapping("/updateTheater/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<theater> updateTheater(
            @PathVariable Long id,
            @RequestBody Theaterdto theaterdto) {

        return ResponseEntity.ok(
                theaterService.updateTheater(id, theaterdto));
    }

    // Delete Theater
    @DeleteMapping("/deletetheater/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTheater(
            @PathVariable Long id) {

        theaterService.deleteTheater(id);

        return ResponseEntity.ok().build();
    }
}
