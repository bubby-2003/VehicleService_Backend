package com.cts.pojos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceCenter {
	private int id;
    private String name;
    private String location;
    private Long contact;

    private String rating;
    private String feedback;
}
