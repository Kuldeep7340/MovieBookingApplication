package com.example.moviebookingapplication2.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class registerrequestdto {
    private String username;
    private String password;
    private String email;
}