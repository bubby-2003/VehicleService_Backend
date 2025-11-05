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

    private int customerId;
    private int vehicleId;
    private int centerId;
//    private int mechanicId;
    
    private LocalDateTime bookingDate;
    private String timeslot;
//    private String feedback;
    private String serviceTypeName;
    private Double serviceTypePrice;
    private LocalDateTime createdAt;
    private String isVerified;
    private String status;
    
    private String serviceCenterName;
    private String vehicleName;
}