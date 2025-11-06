package com.cts.dto;

import com.cts.entity.Mechanic.Availability;
import com.cts.entity.Mechanic.Rating;
import com.cts.entity.Mechanic.VerificationStatus;
import com.cts.entity.Mechanic.Status;
import lombok.Data;

@Data
public class MechanicResponseDTO {
    private int id;
    private String name;
    private String expertise;
    private String skills;
    private Availability availability;
    private Rating rating;
    private VerificationStatus isVerified;
    private Status status;
    private String address;
    private String phone;
    private int centerId;
    private String centerName;
    
    private String responseStatus;
    private String responseMessage;
}