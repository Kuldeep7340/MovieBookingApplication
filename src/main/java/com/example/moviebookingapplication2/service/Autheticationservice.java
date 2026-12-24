package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.user;
import com.example.moviebookingapplication2.dto.*;
import com.example.moviebookingapplication2.jwt.JwtService;
import com.example.moviebookingapplication2.repository.userrepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Service
public class Autheticationservice {

    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private userrepository userrepository;
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private JwtService jwtService;

    public user registernormaluser(registerrequestdto dto) {
        return saveUser(dto, Set.of("ROLE_USER"));
    }

    public user registeradminuser(registerrequestdto dto) {
        return saveUser(dto, Set.of("ROLE_ADMIN", "ROLE_USER"));
    }

    private user saveUser(registerrequestdto dto, Set<String> roles) {
        if (userrepository.findByUsername(dto.getUsername()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "username already taken");
        }
        user user = new user();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRoles(new java.util.HashSet<>(roles));
        return userrepository.save(user);
    }

    public Loginresponsedto login(Loginrequestdto dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword()));
        user user = userrepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found"));
        return Loginresponsedto.builder()
                .jwtTokens(jwtService.generateToken(user))
                .username(user.getUsername())
                .roles(user.getRoles())
                .build();
    }
}
