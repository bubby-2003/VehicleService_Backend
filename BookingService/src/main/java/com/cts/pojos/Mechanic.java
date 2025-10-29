package com.cts.pojos;

import lombok.Data;

@Data
public class Mechanic {
	private Integer id;
    private String email;
    private String name;
    private String expertise;
    private String skills;
    private String availability;
    private String rating;
    private String isVerified;
    private String status;
    private String address;
    private String phone;
    private Integer centerId;
}
