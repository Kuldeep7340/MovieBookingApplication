package com.example.moviebookingapplication2.controller;

import com.example.moviebookingapplication2.service.Autheticationservice;
import com.example.moviebookingapplication2.dto.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class Authcontroller {

    @Autowired private Autheticationservice service;

    @PostMapping("/registernormaluser")
    public ResponseEntity<userresponse> registerNormalUser(@Valid @RequestBody registerrequestdto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userresponse.from(service.registernormaluser(dto)));
    }

    @PostMapping("/Login")
    public ResponseEntity<Loginresponsedto> login(@Valid @RequestBody Loginrequestdto dto) {
        return ResponseEntity.ok(service.login(dto));
    }
}
