package com.example.moviebookingapplication2.service;

import com.example.moviebookingapplication2.Entity.booking;
import com.example.moviebookingapplication2.Entity.bookingstatus;
import com.example.moviebookingapplication2.Entity.show;
import com.example.moviebookingapplication2.Entity.user;
import com.example.moviebookingapplication2.dto.bookingdto;
import com.example.moviebookingapplication2.repository.bookingrepository;
import com.example.moviebookingapplication2.repository.showrepository;
import com.example.moviebookingapplication2.repository.userrepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

@Service
public class bookingservice {

    @Autowired
    private bookingrepository bookingrepository;

    @Autowired
    private showrepository showrepository;

    @Autowired
    private userrepository userrepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public booking createbooking(bookingdto dto, String username) {
        // lock: same show ki dusri booking yahan wait karegi
        show show = showrepository.findByIdForUpdate(dto.getShowId())
                .orElseThrow(() -> new RuntimeException("show not found"));

        List<String> seats = dto.getSeatNumbers();
        Integer count = dto.getNumberOfSeats();

        if (seats == null || count == null || count <= 0 || seats.size() != count) {
            throw new RuntimeException("seat numbers and number of seats must be equal");
        }
        if (new HashSet<>(seats).size() != seats.size()) {
            throw new RuntimeException("same seat selected twice");
        }

        List<booking> active = bookingrepository.findByShowId(show.getId()).stream()
                .filter(b -> b.getBookingStatus() != bookingstatus.CANCELLED)
                .toList();

        int booked = active.stream().mapToInt(booking::getNumberOfSeats).sum();
        if (show.getTheater().getTheaterCapacity() - booked < count) {
            throw new RuntimeException("not enough seats available");
        }
        if (active.stream().anyMatch(b -> b.getSeatNumbers().stream().anyMatch(seats::contains))) {
            throw new RuntimeException("seats are already booked");
        }

        user user = userrepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("user not found"));

        booking booking = new booking();
        booking.setUser(user);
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
                .orElseThrow(() -> new RuntimeException("user not found"));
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
            throw new RuntimeException("booking is not in pending state");
        }
        // TODO: payment verification
        booking.setBookingStatus(bookingstatus.CONFIRMED);
        return bookingrepository.save(booking);
    }

    @Transactional
    public booking cancelbooking(Long id, Authentication auth) {
        booking booking = findBooking(id);
        checkAccess(booking.getUser().getUsername(), auth);
        if (booking.getBookingStatus() == bookingstatus.CANCELLED) {
            throw new RuntimeException("booking already cancelled");
        }
        if (LocalDateTime.now().isAfter(booking.getShow().getShowTime().minusHours(2))) {
            throw new RuntimeException("cannot cancel the booking");
        }
        booking.setBookingStatus(bookingstatus.CANCELLED);
        return bookingrepository.save(booking);
    }

    private void checkAccess(String owner, Authentication auth) {
        boolean admin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!admin && !owner.equals(auth.getName())) {
            throw new AccessDeniedException("access denied");
        }
    }

    private booking findBooking(Long id) {
        return bookingrepository.findById(id)
                .orElseThrow(() -> new RuntimeException("booking not found"));
    }
}