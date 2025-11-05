package com.cts.controller;
 
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cts.dto.ServiceCenterRequestDTO;
import com.cts.dto.ServiceTypeRequestDTO;
import com.cts.dto.ServiceTypeStatusUpdateDTO;
import com.cts.service.ServiceCenterService;
import com.cts.service.ServiceTypeService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
 
@RestController
@RequestMapping("/api/v1/center")
@AllArgsConstructor
public class ServiceCenterController {
 
    private final ServiceCenterService centerService;
    private final ServiceTypeService typeService;
 
    // ========== Service Center APIs ==========
 
    @PostMapping
    public ResponseEntity<?> createCenter(@RequestBody @Valid ServiceCenterRequestDTO centerDto,
                                          @RequestHeader("X-User-Id") int authId,
                                          @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role)) {
            return ResponseEntity.ok(centerService.createServiceCenter(centerDto));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
 
    @PutMapping("/{centerId}")
    public ResponseEntity<?> updateCenter(@Valid @PathVariable int centerId,
                                          @RequestBody @Valid ServiceCenterRequestDTO centerDto,
                                          @RequestHeader("X-User-Id") int authId,
                                          @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role)) {
            return ResponseEntity.ok(centerService.updateServiceCenterById(centerDto, centerId));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
 
    @GetMapping
    public ResponseEntity<?> getAllCenters(@Valid @RequestHeader("X-User-Id") int authId,
                                           @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role) || "USER".equals(role)) {
            return ResponseEntity.ok(centerService.getAllServiceCenters());
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
 
    @GetMapping("/{centerId}")
    public ResponseEntity<?> getCenterById(@Valid @PathVariable int centerId,
                                           @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role) || "USER".equals(role)) {
            return ResponseEntity.ok(centerService.getServiceCenterById(centerId));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
 
    @DeleteMapping("/{centerId}")
    public ResponseEntity<?> deleteCenter(@Valid @PathVariable int centerId,
                                          @RequestHeader("X-User-Id") int authId,
                                          @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role)) {
            centerService.deleteServiceCenterById(centerId);
            return ResponseEntity.ok("Deleted successfully.");
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
 
    // ========== Service Type APIs ==========
 
    @PostMapping("/{centerId}/service")
    public ResponseEntity<?> addServiceType(@Valid @PathVariable int centerId,
                                            @RequestBody @Valid ServiceTypeRequestDTO serviceTypeDto,
                                            @RequestHeader("X-User-Id") int authId,
                                            @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role)) {
            return ResponseEntity.ok(typeService.addServiceType(serviceTypeDto, centerId));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
 
    @PutMapping("/{centerId}/service/{typeId}")
    public ResponseEntity<?> updateServiceType(@Valid @PathVariable int centerId,
                                               @PathVariable int typeId,
                                               @RequestBody @Valid ServiceTypeRequestDTO serviceTypeDto,
                                               @RequestHeader("X-User-Id") int authId,
                                               @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role)) {
            return ResponseEntity.ok(typeService.updateServiceType(typeId, centerId, serviceTypeDto));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
 
    @GetMapping("/{centerId}/service")
    public ResponseEntity<?> getAllServiceTypes(@Valid @PathVariable int centerId,
                                                @RequestHeader("X-User-Id") int authId,
                                                @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role) || "USER".equals(role)) {
            return ResponseEntity.ok(typeService.getAllServiceTypes(centerId));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
 
    @GetMapping("/{centerId}/service/{typeId}")
    public ResponseEntity<?> getServiceTypeById(@Valid @PathVariable int centerId,
                                                @PathVariable int typeId,
                                                @RequestHeader("X-User-Id") int authId,
                                                @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role) || "USER".equals(role)) {
            return ResponseEntity.ok(typeService.getServiceTypeById(typeId, centerId));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
 
    @DeleteMapping("/{centerId}/service/{typeId}")
    public ResponseEntity<?> deleteServiceType(@Valid @PathVariable int centerId,
                                               @PathVariable int typeId,
                                               @RequestHeader("X-User-Id") int authId,
                                               @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role)) {
            typeService.deleteServiceTypeById(typeId, centerId);
            return ResponseEntity.ok("Deleted successfully.");
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
    
    @PatchMapping("/{centerId}/service/{typeId}/status")
    public ResponseEntity<?> updateServiceTypeStatus(@Valid @PathVariable int centerId,
                                                     @PathVariable int typeId,
                                                     @RequestBody ServiceTypeStatusUpdateDTO request,
                                                     @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role)) {
            return ResponseEntity.ok(typeService.updateServiceTypeStatus(centerId, typeId, request.getStatus()));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
    @GetMapping("/{centerId}/service/{typeId}/info")
    public ResponseEntity<?> getServiceTypeInfo(@PathVariable int centerId,
                                                @PathVariable int typeId,
                                                @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role) || "USER".equals(role)) {
            return ResponseEntity.ok(typeService.getServiceTypeInfo(centerId, typeId));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }

}