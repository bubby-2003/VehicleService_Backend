package com.cts.pojos;

import lombok.Data;

@Data
public class ServiceCenter {
	private int id;
    private String name;
    private String location;
    private Long contact;

    private String rating;
    private String feedback;
}
