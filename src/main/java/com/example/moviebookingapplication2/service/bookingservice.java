package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.*;
import com.example.moviebookingapplication2.dto.bookingdto;
import com.example.moviebookingapplication2.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

@Service
public class bookingservice {

    @Autowired private bookingrepository bookingrepository;
    @Autowired private showrepository showrepository;
    @Autowired private userrepository userrepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public booking createbooking(bookingdto dto, String username) {
        show show = showrepository.findByIdForUpdate(dto.getShowId())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "show not found"));
        if (show.getShowTime().isBefore(LocalDateTime.now())) {
            throw error(HttpStatus.BAD_REQUEST, "show already started");
        }

        List<String> seats = dto.getSeatNumbers();
        int count = dto.getNumberOfSeats();
        if (seats.size() != count || new HashSet<>(seats).size() != count) {
            throw error(HttpStatus.BAD_REQUEST, "seat numbers must be unique and match numberOfSeats");
        }

        List<booking> active = bookingrepository.findByShowId(show.getId()).stream()
                .filter(b -> b.getBookingStatus() != bookingstatus.CANCELLED)
                .toList();
        int booked = active.stream().mapToInt(booking::getNumberOfSeats).sum();
        if (show.getTheater().getTheaterCapacity() - booked < count) {
            throw error(HttpStatus.CONFLICT, "not enough seats available");
        }
        if (active.stream().anyMatch(b -> b.getSeatNumbers().stream().anyMatch(seats::contains))) {
            throw error(HttpStatus.CONFLICT, "seats are already booked");
        }

        booking booking = new booking();
        booking.setUser(userrepository.findByUsername(username)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "user not found")));
        booking.setShow(show);
        booking.setNumberOfSeats(count);
        booking.setSeatNumbers(seats);
        booking.setPrice(show.getPrice() * count);
        booking.setBookingTime(LocalDateTime.now());
        booking.setBookingStatus(bookingstatus.PENDING);
        return bookingrepository.save(booking);
    }

    public List<booking> getuserBookings(Long userId, Authentication auth) {
        user user = userrepository.findById(userId)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "user not found"));
        checkAccess(user.getUsername(), auth);
        return bookingrepository.findByUserId(userId);
    }

    public List<booking> getshowbookings(Long showId) {
        return bookingrepository.findByShowId(showId);
    }

    public List<booking> getbookingBystatus(bookingstatus status) {
        return bookingrepository.findByBookingStatus(status);
    }

    @Transactional
    public booking confirmbooking(Long id, Authentication auth) {
        booking booking = findBooking(id);
        checkAccess(booking.getUser().getUsername(), auth);
        if (booking.getBookingStatus() != bookingstatus.PENDING) {
            throw error(HttpStatus.CONFLICT, "booking is not pending");
        }
        booking.setBookingStatus(bookingstatus.CONFIRMED); // TODO: payment verification
        return bookingrepository.save(booking);
    }

    @Transactional
    public booking cancelbooking(Long id, Authentication auth) {
        booking booking = findBooking(id);
        checkAccess(booking.getUser().getUsername(), auth);
        if (booking.getBookingStatus() == bookingstatus.CANCELLED) {
            throw error(HttpStatus.CONFLICT, "booking already cancelled");
        }
        if (LocalDateTime.now().isAfter(booking.getShow().getShowTime().minusHours(2))) {
            throw error(HttpStatus.CONFLICT, "cancellation window closed");
        }
        booking.setBookingStatus(bookingstatus.CANCELLED);
        return bookingrepository.save(booking);
    }

    private void checkAccess(String owner, Authentication auth) {
        boolean admin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!admin && !owner.equals(auth.getName())) {
            throw new AccessDeniedException("access denied");
        }
    }

    private booking findBooking(Long id) {
        return bookingrepository.findById(id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "booking not found"));
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
