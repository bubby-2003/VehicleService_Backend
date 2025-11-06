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

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
 
@RestController
@RequestMapping("/api/v1/center")
@AllArgsConstructor
public class ServiceCenterController {
 
    private final ServiceCenterService centerService;
    private final ServiceTypeService typeService;
 
    // ========== Service Center APIs ==========
 
    @Operation(summary = "Post the service center", description = "Admin create the service center")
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

    @Operation(summary = "Update the center details based on center id", description = "Admin updates the center details based on center id")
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
 
    @Operation(summary = "GET all Servcie Center", description = "Admin get all servcie center")
    @GetMapping
    public ResponseEntity<?> getAllCenters(@Valid @RequestHeader("X-User-Id") int authId,
                                           @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role) || "USER".equals(role)) {
            return ResponseEntity.ok(centerService.getAllServiceCenters());
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
    @Operation(summary = "GET particular service center", description = "Admin and User get particular servcie center  details")
    @GetMapping("/{centerId}")
    public ResponseEntity<?> getCenterById(@Valid @PathVariable int centerId,
                                           @RequestHeader("X-Role") String role) {
        if ("ADMIN".equals(role) || "USER".equals(role)) {
            return ResponseEntity.ok(centerService.getServiceCenterById(centerId));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }
 
    @Operation(summary = "Delete a particular center based on center id", description = "Admin can delete a particular center based on the center id")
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
 
    @Operation(summary = "Post the service type based on the center id", description = "Admin can enter the service type based on the center id")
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
    
    @Operation(summary = "Update the particular service type based on particular service center", description = "Admin can update the particular service type based on a particular service center")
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
    @Operation(summary = "GET all service types of that servcie center", description = "Admin and User get all servicetypes details of that particular service center")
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
    @Operation(summary = "GET particular service type of taht particular center", description = "Admin  and user get partcular servcie type of that particular servcie center ")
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

    @Operation(summary = "Delete the particular center type based on service center id", description = "Admin can update the particular center type based on the center id")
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
    
    @Operation(summary = "Change the status of a particular service type", description = "Admin can update the status of service type based on a particular service center")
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
    
    @Operation(summary = "GET a servcie type name and price", description = "Admin and User get servcie type name and its price ")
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