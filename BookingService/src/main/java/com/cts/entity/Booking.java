package com.cts.entity;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "booking")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int bookingId;
    
    @Column(nullable = false)
    private int customerId;
    
    @Column(nullable = false)
    private int vehicleId;
    
//    private int mechanicId;
    
    @Column(nullable = false)
    private int centerId;

    private LocalDateTime bookingDate;
    private String timeslot;
    private String feedback;

    @Column(name = "createdAt", updatable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private VerificationStatus isVerified = VerificationStatus.NO;

    public enum VerificationStatus {
        YES, NO , REJECTED
    }
    
    @Enumerated(EnumType.STRING)
    private Status status = Status.UPCOMING;
    
    private String serviceTypeName;
    private Double serviceTypePrice;

    public enum Status {
        UPCOMING, COMPLETED, CANCELLED
    }
}