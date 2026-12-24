package com.example.moviebookingapplication2.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Loginrequestdto {
    @NotBlank
    private String username;
    @NotBlank
    private String password;
}
