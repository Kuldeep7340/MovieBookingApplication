package com.example.moviebookingapplication2.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "payments", uniqueConstraints =
        @UniqueConstraint(name = "uk_payment_idem", columnNames = {"user_id", "idempotency_key"}))
public class payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private booking booking;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "idempotency_key", nullable = false, length = 64)
    private String idempotencyKey;

    @Column(nullable = false, unique = true)
    private String razorpayOrderId;

    private String razorpayPaymentId;

    @Column(nullable = false)
    private long amount; // paise mein

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private paymentstatus status;

    private LocalDateTime createdAt;
}
