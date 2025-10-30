package com.cts.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponseDTO {
    
    private int bookingId;

    private String userEmail;
    private int vehicleId;
    private int centerId;
    private String mechanicEmail;
    
    private LocalDateTime bookingDate;
    private String timeslot;
    private String feedback;

    private LocalDateTime createdAt;
    private String isVerified;
    private String status;
}