package com.cts.dto;

import java.time.LocalDateTime;

import com.cts.entity.Booking.Status;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingVehicleResponseDTO {
    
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
    private Status status;
    
    private String centerName;
    private String vehicleName;
    private String registrationNumber;

    private VehicleType vehicleType = VehicleType.CAR;


    public enum VehicleType {
        CAR,BIKE
    }
}