package com.example.moviebookingapplication2.repository;

import com.example.moviebookingapplication2.Entity.payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface paymentrepository extends JpaRepository<payment, Long> {
    Optional<payment> findByUserIdAndIdempotencyKey(Long userId, String idempotencyKey);

    Optional<payment> findByRazorpayOrderId(String razorpayOrderId);

    List<payment> findByBookingId(Long bookingId);

    @Query("select p.booking.id from payment p where p.razorpayOrderId = :orderId")
    Optional<Long> findBookingId(@Param("orderId") String orderId);
}
