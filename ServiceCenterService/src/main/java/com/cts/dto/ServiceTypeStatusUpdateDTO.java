package com.cts.dto;


import com.cts.entity.ServiceType.Status;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceTypeStatusUpdateDTO {
    private Status status; 
}
