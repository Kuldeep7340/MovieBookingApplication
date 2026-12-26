package com.example.moviebookingapplication2.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class registerrequestdto {
    @NotBlank @Size(min = 3, max = 30)
    private String username;
    @NotBlank @Size(min = 8, max = 64)
    private String password;
    @NotBlank @Email
    private String email;
}
