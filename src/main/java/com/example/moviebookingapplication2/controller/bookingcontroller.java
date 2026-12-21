package com.example.moviebookingapplication2.controller;

import com.example.moviebookingapplication2.Entity.booking;
import com.example.moviebookingapplication2.Entity.bookingstatus;
import com.example.moviebookingapplication2.dto.bookingdto;
import com.example.moviebookingapplication2.service.bookingservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/booking")
public class bookingcontroller {

    @Autowired
    private bookingservice bookingservice;

    @PostMapping("/cretebooking")
    public ResponseEntity<booking> CreateBooking(@RequestBody bookingdto dto) {
        return ResponseEntity.ok(bookingservice.createbooking(dto));
    }

    @GetMapping("/getuserbookings/{id}")
    public ResponseEntity<List<booking>> getUserBooking(@PathVariable("id") Long id) {
        return ResponseEntity.ok(bookingservice.getuserBookings(id));
    }

    @GetMapping("/getshowbookings/{id}")
    public ResponseEntity<List<booking>> getShowBooking(@PathVariable("id") Long id) {
        return ResponseEntity.ok(bookingservice.getshowbookings(id));
    }

    @PutMapping("/{id}/confirm")
    public ResponseEntity<booking> ConfirmBooking(@PathVariable("id") Long id) {
        return ResponseEntity.ok(bookingservice.confirmbooking(id));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<booking> CancelBooking(@PathVariable("id") Long id) {
        return ResponseEntity.ok(bookingservice.cancelbooking(id));
    }

    @GetMapping("/getbookingbystatus/{status}")
    public ResponseEntity<List<booking>> GetBookingByStatus(@PathVariable("status") bookingstatus status) {
        return ResponseEntity.ok(bookingservice.getbookingBystatus(status));
    }
}