package com.example.moviebookingapplication2.controller;

import com.example.moviebookingapplication2.Entity.theater;
import com.example.moviebookingapplication2.dto.Theaterdto;
import com.example.moviebookingapplication2.service.TheaterService;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theater")
public class TheaterController {

    @Autowired
    private TheaterService theaterService;

    @PostMapping("/addTheater")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<theater> addTheater(@RequestBody Theaterdto theaterdto){
        return ResponseEntity.ok(theaterService.addTheater(theaterdto));
    }

    @GetMapping("/gettheaterlocation")
    public ResponseEntity<List<theater>>getTheaterByLocation(@RequestParam String location){
        return ResponseEntity.ok(theaterService.getTheaterByLocation(location));
    }
    @PutMapping("/updateTheater")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<theater> updateTheater(@PathVariable Long id,@RequestBody Theaterdto theaterdto){
        return RequestEntity.ok(theaterService.updateTheater(id,theaterdto));
    }

    @DeleteMapping("/deletetheater/{id}")
    public ResponseEntity<theater> deleteTheater(@PathVariable Long id){
        theaterService.deleteTheater(id);
        return ResponseEntity.ok().build();
    }


}
