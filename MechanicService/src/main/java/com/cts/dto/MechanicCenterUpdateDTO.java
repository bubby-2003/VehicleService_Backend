package com.cts.dto;

import com.cts.entity.Mechanic.Status;

import lombok.Data;

@Data
public class MechanicCenterUpdateDTO {
    private int mechanicAuthId;
    private int centerId;
    private Status status;
}
