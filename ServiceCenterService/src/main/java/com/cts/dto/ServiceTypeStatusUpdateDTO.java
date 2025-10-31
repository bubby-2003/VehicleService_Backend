package com.cts.dto;


import com.cts.entity.ServiceType.Status;
import lombok.Data;

@Data
public class ServiceTypeStatusUpdateDTO {
    private Status status; // active or inActive
}
