package com.example.moviebookingapplication2.controller;

import com.example.moviebookingapplication2.Entity.bookingstatus;
import com.example.moviebookingapplication2.service.bookingservice;
import com.example.moviebookingapplication2.dto.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import java.util.List;

@RestController
@RequestMapping("/api/booking")
public class bookingcontroller {

    @Autowired private bookingservice service;

    @PostMapping("/cretebooking")
    public ResponseEntity<bookingresponse> CreateBooking(@Valid @RequestBody bookingdto dto, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingresponse.from(service.createbooking(dto, auth.getName())));
    }

    @GetMapping("/getuserbookings/{id}")
    public List<bookingresponse> getUserBooking(@PathVariable("id") Long id, Authentication auth) {
        return service.getuserBookings(id, auth).stream().map(bookingresponse::from).toList();
    }

    @GetMapping("/getshowbookings/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<bookingresponse> getShowBooking(@PathVariable("id") Long id) {
        return service.getshowbookings(id).stream().map(bookingresponse::from).toList();
    }

    @PutMapping("/{id}/confirm")
    public bookingresponse ConfirmBooking(@PathVariable("id") Long id, Authentication auth) {
        return bookingresponse.from(service.confirmbooking(id, auth));
    }

    @PutMapping("/{id}/cancel")
    public bookingresponse CancelBooking(@PathVariable("id") Long id, Authentication auth) {
        return bookingresponse.from(service.cancelbooking(id, auth));
    }

    @GetMapping("/getbookingbystatus/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<bookingresponse> GetBookingByStatus(@PathVariable("status") bookingstatus status) {
        return service.getbookingBystatus(status).stream().map(bookingresponse::from).toList();
    }
}
