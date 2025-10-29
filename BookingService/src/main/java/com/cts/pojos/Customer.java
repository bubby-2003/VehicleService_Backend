package com.cts.pojos;

import lombok.Data;

@Data
public class Customer {
	private Integer id;
    private String firstName;
    private String lastName;
    private String address;
    private String phone;
    private String email;
    private String status;
}
