package com.example.moviebookingapplication2.Entity;


import jakarta.persistence.Entity;
import lombok.Data;

@Entity
public enum bookingstatus {
    CONFIRMED,
    PENDING,
    CANCELLED
}
