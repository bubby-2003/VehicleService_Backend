package com.cts.pojos;

import com.cts.dto.BookingVehicleResponseDTO.VehicleType;

import lombok.Data;

@Data
public class Vehicles {
	private Integer vehicleId;
    private String email;
    private String make;
    private String model;
    private Integer year;
    private String registrationNumber;
    private VehicleType vehicleType;
    private String engine;
    private String abs;
    private String doors;
    private String ac;
    private String transmission;
    private String fuel;
}
