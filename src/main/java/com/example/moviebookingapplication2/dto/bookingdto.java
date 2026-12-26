package com.example.moviebookingapplication2.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

@Data
public class bookingdto {
    @NotNull @Min(1) @Max(10) private Integer numberOfSeats;
    @NotEmpty private List<@NotBlank String> seatNumbers;
    @NotNull @Positive private Long showId;
}
