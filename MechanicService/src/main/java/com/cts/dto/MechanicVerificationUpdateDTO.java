package com.cts.dto;


import com.cts.entity.Mechanic.Status;
import com.cts.entity.Mechanic.VerificationStatus;
import lombok.Data;

@Data
public class MechanicVerificationUpdateDTO {
    private int mechanicAuthId;
    private VerificationStatus isVerified;
}
