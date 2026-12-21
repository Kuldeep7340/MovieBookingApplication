package com.example.moviebookingapplication2.controller;

import com.example.moviebookingapplication2.Entity.user;
import com.example.moviebookingapplication2.dto.registerrequestdto;
import com.example.moviebookingapplication2.service.Autheticationservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class admincontroller {

    @Autowired
    private Autheticationservice Authenticationservice;

    @PostMapping("/registeradminuser")
    public ResponseEntity<user> RegisterAdminUser(@RequestBody registerrequestdto registerrequestdto){

        return ResponseEntity.ok(Authenticationservice.registeradminuser(registerrequestdto));
    }
}