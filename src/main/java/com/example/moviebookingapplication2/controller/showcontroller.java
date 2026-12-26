package com.example.moviebookingapplication2.controller;

import com.example.moviebookingapplication2.service.showservice;
import com.example.moviebookingapplication2.dto.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/show")
public class showcontroller {

    @Autowired private showservice service;

    @PostMapping("/createshow")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<showresponse> CreateShow(@Valid @RequestBody showdto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(showresponse.from(service.createshow(dto)));
    }

    @GetMapping("/getallshow")
    public List<showresponse> GetAllShow() {
        return service.getallShow().stream().map(showresponse::from).toList();
    }

    @GetMapping("/getshowbymovie/{id}")
    public List<showresponse> GetShowByMovie(@PathVariable("id") Long id) {
        return service.getshowsBymovie(id).stream().map(showresponse::from).toList();
    }

    @GetMapping("/getshowBytheater/{id}")
    public List<showresponse> GetShowByTheater(@PathVariable("id") Long id) {
        return service.getshowsBytheater(id).stream().map(showresponse::from).toList();
    }

    @PutMapping("/updateshow/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public showresponse UpdateShow(@PathVariable("id") Long id, @Valid @RequestBody showdto dto) {
        return showresponse.from(service.updateshow(id, dto));
    }

    @DeleteMapping("/deleteshow/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> DeleteShow(@PathVariable("id") Long id) {
        service.deleteshow(id);
        return ResponseEntity.noContent().build();
    }
}
