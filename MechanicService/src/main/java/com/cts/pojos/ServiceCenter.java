package com.cts.pojos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ServiceCenter {
	private int servicecenterId;

    private String name;
    private String location;
    private String contact;

    private Rating rating=Rating.GOOD;
    
    public enum Rating {
        EXCELLENT, GOOD, AVERAGE, POOR
    }

}
