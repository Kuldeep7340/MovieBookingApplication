package com.example.moviebookingapplication2.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Set;

@Data
@Builder
public class Loginresponsedto {
    private String jwtTokens;
    private String username;
    private Set<String> roles;
}