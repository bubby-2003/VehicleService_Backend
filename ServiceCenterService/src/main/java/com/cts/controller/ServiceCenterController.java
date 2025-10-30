package com.cts.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.cts.dto.ServiceCenterRequestDTO;
import com.cts.dto.ServiceCenterResponseDTO;
import com.cts.dto.ServiceTypeRequestDTO;
import com.cts.dto.ServiceTypeResponseDTO;
import com.cts.service.ServiceCenterService;
import com.cts.service.ServiceTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/admin/center")
@Tag(name = "Service Center Management", description = "APIs for managing service centers and their service types")
@AllArgsConstructor
public class ServiceCenterController {
    
    private ServiceCenterService service;
    private ServiceTypeService typeService;


    @Operation(summary = "Create a new service center", description = "Registers a new service center with details like name, location, and contact info")
    public ResponseEntity<?> createServiceCenter(@RequestBody @Valid ServiceCenterRequestDTO centerDto,
                                           @RequestHeader("X-Role") String role,
                                           @RequestHeader("X-User-Id") int id) {
        if ("SERVICE_CENTER".equals(role)) {
            return ResponseEntity.ok(service.createServiceCenter(centerDto));
        } else {
            return ResponseEntity.status(403).body("Access denied.");
        }
    }

    @Operation(summary = "Get all service centers", description = "Fetches a list of all registered service centers")
    @GetMapping
    public ResponseEntity<List<ServiceCenterResponseDTO>> getAllCenters(@RequestHeader("X-Role") String role,
                                                                     @RequestHeader("X-User-Id") int id) {
    	if ("SERVICE_CENTER".equals(role)) {
	        List<ServiceCenterResponseDTO> centers = service.getAllServiceCenters();
	        return new ResponseEntity<>(centers, HttpStatus.OK);
    	} 
    	else 
    	{
    		return new ResponseEntity<>(HttpStatus.FORBIDDEN);
    	}
    }

    @Operation(summary = "Delete service center", description = "Deletes a service center by its ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteServiceTypeById(@PathVariable Integer typeId,
                                                       @RequestHeader("X-Role") String role,
                                                       @RequestHeader("X-User-Id") int id)
    {
    	if ("SERVICE_CENTER".equals(role)) {
            typeService.deleteServiceTypeById(typeId, id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.FORBIDDEN);
    }

    @Operation(summary = "Get service center by ID", description = "Fetches details of a service center by its ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> getCenterById(@RequestHeader("X-Role") String role,
                                                                   @RequestHeader("X-User-Id") int id)
    {
		if ("SERVICE_CENTER".equals(role)) {
		            ServiceCenterResponseDTO center = service.getServiceCenterById(id);
		            return new ResponseEntity<>(center, HttpStatus.OK);
		        }
		        return new ResponseEntity<>(HttpStatus.FORBIDDEN);
    }

    @Operation(summary = "Update service center", description = "Updates details of a service center by its ID")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCenterById(@RequestBody @Valid ServiceCenterRequestDTO centerDto,
                                                                      @RequestHeader("X-Role") String role,
                                                                      @RequestHeader("X-User-Id") int id) {
    	if ("SERVICE_CENTER".equals(role)) {
            ServiceCenterResponseDTO updated = service.updateServiceCenterById(centerDto, id);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.FORBIDDEN);
    }


    @Operation(summary = "Add service type", description = "Adds a new service type (e.g., oil change, tire replacement) to a service center")
    @PostMapping("/{id}/service")
    public ResponseEntity<?> createServiceType(@RequestBody @Valid ServiceTypeRequestDTO serviceTypeDto,
                                                                     @RequestHeader("X-Role") String role,
                                                                     @RequestHeader("X-User-Id") int id) {
    	if ("SERVICE_CENTER".equals(role)) {
            ServiceTypeResponseDTO newType = typeService.addServiceType(serviceTypeDto, id);
            return new ResponseEntity<>(newType, HttpStatus.CREATED);
        }
        return new ResponseEntity<>(HttpStatus.FORBIDDEN);

    }
    
    @Operation(summary = "Get all service types", description = "Fetches all service types offered by a specific service center")
    @GetMapping("/{id}/service")
    public ResponseEntity<?> getAllServiceTypes(@RequestHeader("X-Role") String role,
                                                                           @RequestHeader("X-User-Id") int id) {
    	if ("SERVICE_CENTER".equals(role)) {
            List<ServiceTypeResponseDTO> types = typeService.getAllServiceTypes(id);
            return new ResponseEntity<>(types, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.FORBIDDEN);

    }

    @Operation(summary = "Delete service type", description = "Deletes a specific service type from a service center")
    @DeleteMapping("/{id}/service/{typeId}")
    public ResponseEntity<?> deleteServiceTypeById(@PathVariable int typeId,
                                                   @RequestHeader("X-Role") String role,
                                                   @RequestHeader("X-User-Id") int id)
	    {
	    	if ("SERVICE_CENTER".equals(role)) {
		        typeService.deleteServiceTypeById(typeId, id);
		        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	    } 
	    	else {
	        return new ResponseEntity<>(HttpStatus.FORBIDDEN);
	    }
    }

    @Operation(summary = "Get service type by ID", description = "Fetches details of a specific service type from a service center")
    @GetMapping("/{id}/service/{typeId}")

    public ResponseEntity<?> getServiceTypeId(@PathVariable Integer typeId,
                                                                    @RequestHeader("X-Role") String role,
                                                                    @RequestHeader("X-User-Id") int id) {
    	if ("SERVICE_CENTER".equals(role)) {
            ServiceTypeResponseDTO type = typeService.getServiceTypeById(typeId, id);
            return new ResponseEntity<>(type, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.FORBIDDEN);
    }

    @Operation(summary = "Update service type", description = "Updates details of a specific service type in a service center")
    @PutMapping("/{id}/service/{typeId}")

    public ResponseEntity<?> updateServiceTypeById(@RequestBody @Valid ServiceTypeRequestDTO serviceTypeDto,
                                                                         @PathVariable Integer typeId,
                                                                         @RequestHeader("X-Role") String role,
                                                                         @RequestHeader("X-User-Id") int id)
    {
    	if ("SERVICE_CENTER".equals(role)) {
            ServiceTypeResponseDTO updated = typeService.updateServiceType(typeId, id, serviceTypeDto);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.FORBIDDEN);

    }
}