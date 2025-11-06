package com.cts.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.cts.pojos.ServiceCenter;

@FeignClient(name="ServiceCenterService")
public interface ServiceCenterClient {
	
	@GetMapping("/api/v1/center")
    public ResponseEntity<?> getAllCenters(@RequestHeader("X-User-Id") int authId,
                                           @RequestHeader("X-Role") String role);
 
    @GetMapping("/api/v1/center/{centerId}")
    ServiceCenter getCenterById(@PathVariable int centerId,
                                           @RequestHeader("X-Role") String role);

}
