package com.cts.entity;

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
    private Integer id;   

    private Integer authId;  
    
    private String firstName;
    private String lastName;
    private String address;
    private String phone;

    @Enumerated(EnumType.STRING)
    private Status status = Status.active;

    public enum Status {
        active, inActive
    }


}