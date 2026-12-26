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
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class admincontroller {

    @Autowired private Autheticationservice service;

    @PostMapping("/registeradminuser")
    public ResponseEntity<userresponse> RegisterAdminUser(@Valid @RequestBody registerrequestdto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userresponse.from(service.registeradminuser(dto)));
    }
}
