package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.*;
import com.example.moviebookingapplication2.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class paymentservice {

    @Autowired private paymentrepository paymentrepository;
    @Autowired private bookingrepository bookingrepository;
    @Autowired private RazorpayClient razorpay;

    // same Idempotency-Key = same order wapas, naya order nahi
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public payment createOrder(Long bookingId, String key, String username) {
        if (key.isBlank() || key.length() > 64) {
            throw error(HttpStatus.BAD_REQUEST, "Idempotency-Key must be 1 to 64 characters");
        }
        booking booking = lockBooking(bookingId);
        requireOwner(booking, username);
        Long userId = booking.getUser().getId();

        payment existing = paymentrepository.findByUserIdAndIdempotencyKey(userId, key).orElse(null);
        if (existing != null) {
            if (!existing.getBooking().getId().equals(bookingId)) {
                throw error(HttpStatus.CONFLICT, "Idempotency-Key already used for another booking");
            }
            return existing;
        }
        if (booking.getBookingStatus() != bookingstatus.PENDING) {
            throw error(HttpStatus.CONFLICT, "booking is not pending");
        }

        long amount = Math.round(booking.getPrice() * 100);
        payment payment = new payment();
        payment.setBooking(booking);
        payment.setUserId(userId);
        payment.setIdempotencyKey(key);
        payment.setAmount(amount);
        payment.setRazorpayOrderId(razorpay.createOrder(amount, "booking_" + bookingId));
        payment.setStatus(paymentstatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());
        return paymentrepository.save(payment);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public payment verify(String orderId, String paymentId, String signature, String username) {
        if (!razorpay.validPaymentSignature(orderId, paymentId, signature)) {
            throw error(HttpStatus.BAD_REQUEST, "invalid payment signature");
        }
        booking booking = lockBooking(bookingIdOf(orderId));
        requireOwner(booking, username);
        return markPaid(booking, orderId, paymentId);
    }

    // webhook ka signature controller mein check ho chuka hai
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void captured(String orderId, String paymentId, long amount) {
        Long bookingId = paymentrepository.findBookingId(orderId).orElse(null);
        if (bookingId == null) {
            return;
        }
        booking booking = lockBooking(bookingId);
        if (paymentrepository.findByRazorpayOrderId(orderId).orElseThrow().getAmount() == amount) {
            markPaid(booking, orderId, paymentId);
        }
    }

    private payment markPaid(booking booking, String orderId, String paymentId) {
        payment payment = paymentrepository.findByRazorpayOrderId(orderId).orElseThrow();
        if (payment.getStatus() != paymentstatus.PENDING) {
            return payment; // dobara aaya to kuch nahi badalta
        }
        payment.setRazorpayPaymentId(paymentId);
        if (booking.getBookingStatus() == bookingstatus.PENDING) {
            booking.setBookingStatus(bookingstatus.CONFIRMED);
            payment.setStatus(paymentstatus.SUCCESS);
        } else {
            // hold expire ho gaya ya pehle hi paid: paisa wapas karna hoga
            payment.setStatus(paymentstatus.REFUND_REQUIRED);
        }
        return payment;
    }

    private Long bookingIdOf(String orderId) {
        return paymentrepository.findBookingId(orderId)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "order not found"));
    }

    private booking lockBooking(Long id) {
        return bookingrepository.findByIdForUpdate(id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "booking not found"));
    }

    private void requireOwner(booking booking, String username) {
        if (!booking.getUser().getUsername().equals(username)) {
            throw error(HttpStatus.FORBIDDEN, "access denied");
        }
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
