package com.example.moviebookingapplication2.dto;

import jakarta.validation.constraints.NotBlank;

public record verifypaymentdto(@NotBlank String razorpayOrderId,
                               @NotBlank String razorpayPaymentId,
                               @NotBlank String razorpaySignature) {
}
