package com.cts.entity;

import com.cts.enums.CustomerStatus;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;   

    @Column(unique = true,nullable = false)
    private int authId;  
    
    private String firstName;
    private String lastName;
    private String address;
    private String phone;

    @Enumerated(EnumType.STRING)
    private CustomerStatus status = CustomerStatus.ACTIVE;



}