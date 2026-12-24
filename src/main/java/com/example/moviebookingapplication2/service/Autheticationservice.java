package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.user;
import com.example.moviebookingapplication2.dto.Loginrequestdto;
import com.example.moviebookingapplication2.dto.Loginresponsedto;
import com.example.moviebookingapplication2.dto.registerrequestdto;
import com.example.moviebookingapplication2.jwt.JwtService;
import com.example.moviebookingapplication2.repository.userrepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class Autheticationservice {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private userrepository userrepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    public user registernormaluser(registerrequestdto dto) {
        Set<String> roles = new HashSet<>();
        roles.add("ROLE_USER");
        return saveUser(dto, roles);
    }

    public user registeradminuser(registerrequestdto dto) {
        Set<String> roles = new HashSet<>();
        roles.add("ROLE_ADMIN");
        roles.add("ROLE_USER");
        return saveUser(dto, roles);
    }

    private user saveUser(registerrequestdto dto, Set<String> roles) {
        if (userrepository.findByUsername(dto.getUsername()).isPresent()) {
            throw new RuntimeException("user already registered");
        }
        user user = new user();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRoles(roles);
        return userrepository.save(user);
    }

    public Loginresponsedto login(Loginrequestdto dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword()));

        user user = userrepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new RuntimeException("user not found"));

        String token = jwtService.generateToken(user);
        return Loginresponsedto.builder()
                .jwtTokens(token)
                .username(user.getUsername())
                .roles(user.getRoles())
                .build();
    }
}