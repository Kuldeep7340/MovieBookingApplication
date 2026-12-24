package com.example.moviebookingapplication2.dto;

import com.example.moviebookingapplication2.Entity.user;
import java.util.Set;

public record userresponse(Long id, String username, String email, Set<String> roles) {
    public static userresponse from(user u) {
        return new userresponse(u.getId(), u.getUsername(), u.getEmail(), u.getRoles());
    }
}
