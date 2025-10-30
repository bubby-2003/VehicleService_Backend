package com.cts.dto;

import com.cts.enums.CustomerStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponseDTO {
    private Integer id;
    private int authId;
    private String firstName;
    private String lastName;
    private String address;
    private String phone;
    private CustomerStatus status;
    
    
}
