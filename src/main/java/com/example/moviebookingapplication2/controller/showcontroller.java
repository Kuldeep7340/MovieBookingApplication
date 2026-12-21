package com.example.moviebookingapplication2.controller;

import com.example.moviebookingapplication2.Entity.show;
import com.example.moviebookingapplication2.dto.showdto;
import com.example.moviebookingapplication2.service.showservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/show")
public class showcontroller {

    @Autowired
    private showservice showservice;

    @PostMapping("/createshow")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<show> CreateShow(@RequestBody showdto dto) {
        return ResponseEntity.ok(showservice.createshow(dto));
    }

    @GetMapping("/getallshow")
    public ResponseEntity<List<show>> GetAllShow() {
        return ResponseEntity.ok(showservice.getallShow());
    }

    @GetMapping("/getshowbymovie/{id}")
    public ResponseEntity<List<show>> GetShowByMovie(@PathVariable("id") Long id) {
        return ResponseEntity.ok(showservice.getshowsBymovie(id));
    }

    @GetMapping("/getshowBytheater/{id}")
    public ResponseEntity<List<show>> GetShowByTheater(@PathVariable("id") Long id) {
        return ResponseEntity.ok(showservice.getshowsBytheater(id));
    }

    @PutMapping("/updateshow/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<show> UpdateShow(@PathVariable("id") Long id, @RequestBody showdto dto) {
        return ResponseEntity.ok(showservice.updateshow(id, dto));
    }

    @DeleteMapping("/deleteshow/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> DeleteShow(@PathVariable("id") Long id) {
        showservice.deleteshow(id);
        return ResponseEntity.ok().build();
    }
}