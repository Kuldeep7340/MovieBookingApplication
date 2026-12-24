package com.example.moviebookingapplication2.controller;

import com.example.moviebookingapplication2.Entity.booking;
import com.example.moviebookingapplication2.Entity.bookingstatus;
import com.example.moviebookingapplication2.dto.bookingdto;
import com.example.moviebookingapplication2.service.bookingservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/booking")
public class bookingcontroller {

    @Autowired
    private bookingservice bookingservice;

    @PostMapping("/cretebooking")
    public ResponseEntity<booking> CreateBooking(@RequestBody bookingdto dto, Authentication auth) {
        return ResponseEntity.ok(bookingservice.createbooking(dto, auth.getName()));
    }

    @GetMapping("/getuserbookings/{id}")
    public ResponseEntity<List<booking>> getUserBooking(@PathVariable("id") Long id, Authentication auth) {
        return ResponseEntity.ok(bookingservice.getuserBookings(id, auth));
    }

    @GetMapping("/getshowbookings/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<booking>> getShowBooking(@PathVariable("id") Long id) {
        return ResponseEntity.ok(bookingservice.getshowbookings(id));
    }

    @PutMapping("/{id}/confirm")
    public ResponseEntity<booking> ConfirmBooking(@PathVariable("id") Long id, Authentication auth) {
        return ResponseEntity.ok(bookingservice.confirmbooking(id, auth));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<booking> CancelBooking(@PathVariable("id") Long id, Authentication auth) {
        return ResponseEntity.ok(bookingservice.cancelbooking(id, auth));
    }

    @GetMapping("/getbookingbystatus/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<booking>> GetBookingByStatus(@PathVariable("status") bookingstatus status) {
        return ResponseEntity.ok(bookingservice.getbookingBystatus(status));
    }
}