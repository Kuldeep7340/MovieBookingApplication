package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.*;
import com.example.moviebookingapplication2.dto.bookingdto;
import com.example.moviebookingapplication2.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class bookingservice {

    @Autowired private bookingrepository bookingrepository;
    @Autowired private showrepository showrepository;
    @Autowired private userrepository userrepository;
    @Autowired private showseatrepository showseatrepository;
    @Autowired private paymentrepository paymentrepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public booking createbooking(bookingdto dto, String username) {
        show show = showrepository.findById(dto.getShowId())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "show not found"));
        if (show.getShowTime().isBefore(LocalDateTime.now())) {
            throw error(HttpStatus.BAD_REQUEST, "show already started");
        }

        List<String> seatNumbers = dto.getSeatNumbers().stream()
                .map(s -> s.trim().toUpperCase())
                .toList();
        int count = dto.getNumberOfSeats();
        if (seatNumbers.size() != count || seatNumbers.stream().distinct().count() != count) {
            throw error(HttpStatus.BAD_REQUEST, "seat numbers must be unique and match numberOfSeats");
        }

        // selected seat rows lock: dusri request yahan wait karegi
        List<showseat> seats = showseatrepository.lockSeats(show.getId(), seatNumbers);
        if (seats.size() != count) {
            throw error(HttpStatus.BAD_REQUEST, "invalid seat number");
        }
        if (seats.stream().anyMatch(s -> s.getBooking() != null)) {
            throw error(HttpStatus.CONFLICT, "seats are already booked");
        }

        booking booking = new booking();
        booking.setUser(userrepository.findByUsername(username)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "user not found")));
        booking.setShow(show);
        booking.setNumberOfSeats(count);
        booking.setSeatNumbers(new ArrayList<>(seatNumbers));
        booking.setPrice(show.getPrice() * count);
        booking.setBookingTime(LocalDateTime.now());
        booking.setBookingStatus(bookingstatus.PENDING);

        booking saved = bookingrepository.save(booking);
        seats.forEach(s -> s.setBooking(saved));
        return saved;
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
    public booking cancelbooking(Long id, Authentication auth) {
        booking booking = lockBooking(id);
        checkAccess(booking.getUser().getUsername(), auth);
        if (booking.getBookingStatus() == bookingstatus.CANCELLED) {
            throw error(HttpStatus.CONFLICT, "booking already cancelled");
        }
        if (LocalDateTime.now().isAfter(booking.getShow().getShowTime().minusHours(2))) {
            throw error(HttpStatus.CONFLICT, "cancellation window closed");
        }
        booking.setBookingStatus(bookingstatus.CANCELLED);
        showseatrepository.findByBookingId(id).forEach(s -> s.setBooking(null));
        paymentrepository.findByBookingId(id).stream()
                .filter(p -> p.getStatus() == paymentstatus.SUCCESS)
                .forEach(p -> p.setStatus(paymentstatus.REFUND_REQUIRED));
        return booking;
    }

    @Transactional
    public void expirebooking(Long id) {
        booking booking = lockBooking(id);
        if (booking.getBookingStatus() != bookingstatus.PENDING) {
            return;
        }
        booking.setBookingStatus(bookingstatus.CANCELLED);
        showseatrepository.findByBookingId(id).forEach(s -> s.setBooking(null));
    }

    private void checkAccess(String owner, Authentication auth) {
        boolean admin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!admin && !owner.equals(auth.getName())) {
            throw new AccessDeniedException("access denied");
        }
    }

    private booking lockBooking(Long id) {
        return bookingrepository.findByIdForUpdate(id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "booking not found"));
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
