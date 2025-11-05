package com.cts.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.cts.circuitbreaker.CircuitBreakerConfig;
import com.cts.dto.CustomerRequestDTO;
import com.cts.dto.CustomerResponseDTO;
import com.cts.entity.Customer;
import com.cts.enums.CustomerStatus;
import com.cts.exception.ResourceAlreadyExist;
import com.cts.repository.CustomerRepository;
import com.cts.service.CustomerService;

import lombok.AllArgsConstructor; 
@Service
@AllArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;
    private final CircuitBreakerConfig circuitBreakerConfig;

    @Override
    public CustomerResponseDTO createProfile(CustomerRequestDTO userDto, int authId) {
    	
        if (circuitBreakerConfig.customerExistsByAuthId(authId)) {
            throw new ResourceAlreadyExist("User profile already exists.");
        }

        Customer user = modelMapper.map(userDto, Customer.class);
        user.setAuthId(authId);
        user.setStatus(CustomerStatus.ACTIVE);
        Customer savedUser = customerRepository.save(user);

        return modelMapper.map(savedUser, CustomerResponseDTO.class);
    }

    @Override
    public CustomerResponseDTO updateProfileByAuthId( CustomerRequestDTO updatedUserDto,int authId) {
    	Customer existingUser = circuitBreakerConfig.getCustomerByAuthId(authId);

        modelMapper.map(updatedUserDto, existingUser);
        Customer updatedUser = customerRepository.save(existingUser);

        return modelMapper.map(updatedUser, CustomerResponseDTO.class);
    }

    @Override
    public CustomerResponseDTO viewProfileByAuthId(int authId) {
        Customer user = circuitBreakerConfig.getCustomerByAuthId(authId);

        return modelMapper.map(user, CustomerResponseDTO.class);
    }
    @Override

    public List<CustomerResponseDTO> getAllCustomers() {

        List<Customer> customers = customerRepository.findAll();

        return customers.stream()

            .map(c -> modelMapper.map(c, CustomerResponseDTO.class))

            .collect(Collectors.toList());

    }

     

}
