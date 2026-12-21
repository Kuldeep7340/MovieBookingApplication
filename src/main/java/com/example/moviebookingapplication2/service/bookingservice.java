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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class bookingservice {

    @Autowired
    private bookingrepository bookingrepository;

    @Autowired
    private showrepository showrepository;

    @Autowired
    private userrepository userrepository;

    @Transactional
    public booking createbooking(bookingdto dto) {
        show show = showrepository.findById(dto.getShowId())
                .orElseThrow(() -> new RuntimeException("show not found"));

        List<String> seats = dto.getSeatNumbers();
        Integer count = dto.getNumberofseats();

        if (seats == null || count == null || count <= 0 || seats.size() != count) {
            throw new RuntimeException("seat numbers and number of seats must be equal");
        }
        if (new HashSet<>(seats).size() != seats.size()) {
            throw new RuntimeException("same seat selected twice");
        }
        if (!isSeatsAvailable(show.getId(), count)) {
            throw new RuntimeException("not enough seats available");
        }
        validateDuplicateSeats(show.getId(), seats);

        user user = userrepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("user not found"));

        booking booking = new booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setNumberofseats(count);
        booking.setSeatNumbers(seats);
        booking.setPrice(calculateTotalAmount(show.getPrice(), count));
        booking.setBookingTime(LocalDateTime.now());
        booking.setBookingStatus(bookingstatus.PENDING);
        return bookingrepository.save(booking);
    }

    public List<booking> getuserBookings(Long userid) {
        return bookingrepository.findByUserId(userid);
    }

    public List<booking> getshowbookings(Long showid) {
        return bookingrepository.findByShowId(showid);
    }

    public List<booking> getbookingBystatus(bookingstatus status) {
        return bookingrepository.findByBookingStatus(status);
    }

    @Transactional
    public booking confirmbooking(Long bookingId) {
        booking booking = findBooking(bookingId);
        if (booking.getBookingStatus() != bookingstatus.PENDING) {
            throw new RuntimeException("booking is not in pending state");
        }
        // PAYMENT PROCESS
        booking.setBookingStatus(bookingstatus.CONFIRMED);
        return bookingrepository.save(booking);
    }

    @Transactional
    public booking cancelbooking(Long bookingId) {
        booking booking = findBooking(bookingId);
        validateCancellation(booking);
        booking.setBookingStatus(bookingstatus.CANCELLED);
        return bookingrepository.save(booking);
    }

    public void validateCancellation(booking booking) {
        if (booking.getBookingStatus() == bookingstatus.CANCELLED) {
            throw new RuntimeException("booking already cancelled");
        }
        LocalDateTime deadline = booking.getShow().getShowTime().minusHours(2);
        if (LocalDateTime.now().isAfter(deadline)) {
            throw new RuntimeException("cannot cancel the booking");
        }
    }

    public boolean isSeatsAvailable(Long showId, Integer numberofseats) {
        show show = showrepository.findById(showId)
                .orElseThrow(() -> new RuntimeException("show not found"));
        int bookedSeats = show.getBookings().stream()
                .filter(b -> b.getBookingStatus() != bookingstatus.CANCELLED)
                .mapToInt(booking::getNumberofseats)
                .sum();
        return show.getTheater().getTheaterCapacity() - bookedSeats >= numberofseats;
    }

    public void validateDuplicateSeats(Long showId, List<String> seatNumbers) {
        show show = showrepository.findById(showId)
                .orElseThrow(() -> new RuntimeException("show not found"));

        Set<String> occupiedSeats = show.getBookings().stream()
                .filter(b -> b.getBookingStatus() != bookingstatus.CANCELLED)
                .flatMap(b -> b.getSeatNumbers().stream())
                .collect(Collectors.toSet());

        if (seatNumbers.stream().anyMatch(occupiedSeats::contains)) {
            throw new RuntimeException("seats are already booked");
        }
    }

    private booking findBooking(Long id) {
        return bookingrepository.findById(id)
                .orElseThrow(() -> new RuntimeException("booking not found"));
    }

    private double calculateTotalAmount(double price, int numberofseats) {
        return price * numberofseats;
    }
}