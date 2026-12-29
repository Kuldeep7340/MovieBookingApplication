package com.example.moviebookingapplication2.dto;

import com.example.moviebookingapplication2.Entity.payment;
import com.example.moviebookingapplication2.Entity.paymentstatus;

public record paymentresponse(Long bookingId, String razorpayOrderId, String keyId,
                              long amount, String currency, paymentstatus status) {
    public static paymentresponse from(payment p, String keyId) {
        return new paymentresponse(p.getBooking().getId(), p.getRazorpayOrderId(), keyId,
                p.getAmount(), "INR", p.getStatus());
    }
}
