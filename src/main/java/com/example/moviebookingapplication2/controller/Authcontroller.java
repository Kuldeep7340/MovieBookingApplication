package com.example.moviebookingapplication2.controller;

import com.example.moviebookingapplication2.Entity.user;
import com.example.moviebookingapplication2.dto.Loginrequestdto;
import com.example.moviebookingapplication2.dto.Loginresponsedto;
import com.example.moviebookingapplication2.dto.registerrequestdto;
import com.example.moviebookingapplication2.service.Autheticationservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class Authcontroller {

    @Autowired
    private Autheticationservice Authenticationservice;

    @PostMapping("/registernormaluser")
    public ResponseEntity<user> registerNormalUser(@RequestBody registerrequestdto dto) {
        return ResponseEntity.ok(Authenticationservice.registernormaluser(dto));
    }

    @PostMapping("/Login")
    public ResponseEntity<Loginresponsedto> login(@RequestBody Loginrequestdto dto) {
        return ResponseEntity.ok(Authenticationservice.login(dto));
    }
}