package com.cts.client;

import java.util.Optional;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.cts.pojos.ServiceCenter;
import com.cts.pojos.ServiceTypeInfoDTO;

@FeignClient(name = "ServiceCenterService")
public interface ServiceCenterClient {

    @GetMapping("/api/v1/center/{centerId}")
    Optional<ServiceCenter> getCenterById(@PathVariable int centerId, @RequestHeader("X-Role") String role);

    @GetMapping("/api/v1/center/{centerId}/service/{typeId}/info")
    Optional<ServiceTypeInfoDTO> getServiceTypeInfo(@PathVariable("centerId") int centerId,
                                                    @PathVariable("typeId") int typeId,
                                                    @RequestHeader("X-Role") String role);
}

