package com.cts.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
public class MechanicCenterUpdateDTO {
    private int mechanicAuthId; // the mechanic you want to update
    private int centerId;       // the new center to assign
}
