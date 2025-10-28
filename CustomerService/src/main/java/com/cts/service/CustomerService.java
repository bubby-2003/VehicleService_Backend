package com.cts.service;

import com.cts.dto.CustomerRequestDTO;
import com.cts.dto.CustomerResponseDTO;

public interface CustomerService {
    CustomerResponseDTO createProfile(int id,CustomerRequestDTO userDto);
    CustomerResponseDTO updateProfile(int id, CustomerRequestDTO updatedUserDto);
    CustomerResponseDTO viewProfile(int id);
}
