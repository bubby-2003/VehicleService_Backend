package com.cts.service;

import com.cts.dto.CustomerRequestDTO;
import com.cts.dto.CustomerResponseDTO;
import java.util.List;

public interface CustomerService {
    CustomerResponseDTO createProfile(CustomerRequestDTO userDto, int id);
    CustomerResponseDTO updateProfileByAuthId(CustomerRequestDTO updatedUserDto,int id);
    CustomerResponseDTO viewProfileByAuthId(int id);
    List<CustomerResponseDTO> getAllCustomers();
	CustomerResponseDTO getByCustomerId(int customerId);
}
