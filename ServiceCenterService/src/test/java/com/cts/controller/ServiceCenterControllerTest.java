package com.cts.controller;
 
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.cts.ServiceCenterServiceApplication;
import com.cts.dto.ServiceCenterRequestDTO;
import com.cts.dto.ServiceCenterResponseDTO;
import com.cts.dto.ServiceTypeInfoDTO;
import com.cts.dto.ServiceTypeRequestDTO;
import com.cts.dto.ServiceTypeResponseDTO;
import com.cts.dto.ServiceTypeStatusUpdateDTO;
import com.cts.entity.ServiceCenter.Rating;
import com.cts.entity.ServiceType.Status;
import com.cts.service.ServiceCenterService;
import com.cts.service.ServiceTypeService;
import com.fasterxml.jackson.databind.ObjectMapper;
 
// Note: Removed @InjectMocks and the ServiceCenterController field, as @WebMvcTest handles setup.
 
@WebMvcTest(ServiceCenterController.class)
 
@ContextConfiguration(classes = ServiceCenterServiceApplication.class)
 
public class ServiceCenterControllerTest {
 
	@Autowired
 
	private MockMvc mockMvc;
 
	// Use @MockBean for all service dependencies
 
	@MockitoBean
 
	private ServiceCenterService centerService;
 
	@MockitoBean
 
	private ServiceTypeService typeService;
 
	@Autowired
 
	private ObjectMapper objectMapper;
 
	private final int CENTER_ID = 1;
 
	private final int TYPE_ID = 2;
 
	private final ServiceCenterRequestDTO centerRequestDto = new ServiceCenterRequestDTO("Center1", "Location1", "2345678901",Rating.GOOD);
 
	private final ServiceCenterResponseDTO centerResponseDto = new ServiceCenterResponseDTO(CENTER_ID, "Center1", "Location1", 2345678901L, Rating.GOOD);
 
	private final ServiceTypeRequestDTO typeRequestDto = new ServiceTypeRequestDTO("Oil Change", "Oil change", 500.0, Status.ACTIVE);
 
	private final ServiceTypeResponseDTO typeResponseDto = new ServiceTypeResponseDTO(TYPE_ID, "Oil Change", "Oil change", 500.0, Status.ACTIVE, CENTER_ID);
 
	private final ServiceTypeInfoDTO typeInfoDto = new ServiceTypeInfoDTO("Oil Change Info", 500.0);
 
	@Test
 
	void createCenter_AdminRole_ShouldReturnOk() throws Exception {
 
		when(centerService.createServiceCenter(any(ServiceCenterRequestDTO.class))).thenReturn(centerResponseDto);
 
		mockMvc.perform(post("/api/v1/center")
 
				.header("X-User-Id", 1).header("X-Role", "ADMIN")
 
				.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(centerRequestDto)))
 
				.andExpect(status().isOk())
 
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
 
				.andExpect(jsonPath("$.servicecenterId").value(CENTER_ID));
 
		verify(centerService, times(1)).createServiceCenter(any());
 
	}
 
    // 🆕 Test the forbidden access path coverage for createCenter
 
	@Test
 
	void createCenter_UserRole_ShouldReturnForbidden() throws Exception {
 
		mockMvc.perform(post("/api/v1/center").header("X-User-Id", 2).header("X-Role", "USER")
 
				.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(centerRequestDto)))
 
				.andExpect(status().isForbidden()).andExpect(content().string("Access denied."));
 
		verify(centerService, never()).createServiceCenter(any());
 
	}
 
	@Test
 
	void updateCenter_AdminRole_ShouldReturnUpdatedCenterDto() throws Exception {
 
		when(centerService.updateServiceCenterById(any(ServiceCenterRequestDTO.class), eq(CENTER_ID))).thenReturn(centerResponseDto);
 
		mockMvc.perform(put("/api/v1/center/{centerId}", CENTER_ID)
 
				.header("X-User-Id", 1).header("X-Role", "ADMIN")
 
				.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(centerRequestDto)))
 
				.andExpect(status().isOk())
 
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
 
				.andExpect(jsonPath("$.servicecenterId").value(CENTER_ID))
 
				.andExpect(jsonPath("$.name").value("Center1"));
 
		verify(centerService, times(1)).updateServiceCenterById(any(), eq(CENTER_ID));
 
	}
 
    // 🆕 Test the forbidden access path coverage for updateCenter
 
	@Test
 
	void updateCenter_UserRole_ShouldReturnForbidden() throws Exception {
 
		mockMvc.perform(put("/api/v1/center/{centerId}", CENTER_ID)
 
				.header("X-User-Id", 2).header("X-Role", "USER")
 
				.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(centerRequestDto)))
 
				.andExpect(status().isForbidden()).andExpect(content().string("Access denied."));
 
		verify(centerService, never()).updateServiceCenterById(any(), anyInt());
 
	}
	// 🆕 Test the successful USER path for getAllCenters
		@Test
		void getAllCenters_UserRole_ShouldReturnList() throws Exception {
			List<ServiceCenterResponseDTO> mockList = List.of(centerResponseDto);
			when(centerService.getAllServiceCenters()).thenReturn(mockList);
	
			mockMvc.perform(get("/api/v1/center").header("X-User-Id", 2).header("X-Role", "USER"))
					.andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
					.andExpect(jsonPath("$.length()").value(1))
					.andExpect(jsonPath("$[0].servicecenterId").value(CENTER_ID));
			
			verify(centerService, times(1)).getAllServiceCenters();
		}
	    
	    // 🆕 Test the forbidden access path coverage for getAllCenters
		@Test
		void getAllCenters_UnknownRole_ShouldReturnForbidden() throws Exception {
			mockMvc.perform(get("/api/v1/center").header("X-User-Id", 3).header("X-Role", "GUEST"))
					.andExpect(status().isForbidden()).andExpect(content().string("Access denied."));
			
			verify(centerService, never()).getAllServiceCenters();
		}
	
		@Test
		void getAllCenters_AdminRole_ShouldReturnList() throws Exception {
			ServiceCenterResponseDTO dto1 = new ServiceCenterResponseDTO(1, "Center1", "Loc1", 111L, Rating.GOOD);
			ServiceCenterResponseDTO dto2 = new ServiceCenterResponseDTO(2, "Center2", "Loc2", 222L, Rating.GOOD);
			List<ServiceCenterResponseDTO> mockList = List.of(dto1, dto2);
	
			when(centerService.getAllServiceCenters()).thenReturn(mockList);
	
			mockMvc.perform(get("/api/v1/center").header("X-User-Id", 1).header("X-Role", "ADMIN"))
					.andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
					.andExpect(jsonPath("$.length()").value(2)).andExpect(jsonPath("$[0].servicecenterId").value(1));
			
			verify(centerService, times(1)).getAllServiceCenters();
		}
	
	    // 🆕 Test the successful ADMIN path for getCenterById
		@Test
		void getCenterById_AdminRole_ShouldReturnOk() throws Exception {
			when(centerService.getServiceCenterById(CENTER_ID)).thenReturn(centerResponseDto);
			
			mockMvc.perform(get("/api/v1/center/{centerId}", CENTER_ID).header("X-Role", "ADMIN"))
					.andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
					.andExpect(jsonPath("$.servicecenterId").value(CENTER_ID));
			
			verify(centerService, times(1)).getServiceCenterById(CENTER_ID);
		}
		
	    // 🆕 Test the successful USER path for getCenterById
		@Test
		void getCenterById_UserRole_ShouldReturnOk() throws Exception {
			when(centerService.getServiceCenterById(CENTER_ID)).thenReturn(centerResponseDto);
			
			mockMvc.perform(get("/api/v1/center/{centerId}", CENTER_ID).header("X-Role", "USER"))
					.andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
					.andExpect(jsonPath("$.servicecenterId").value(CENTER_ID));
			
			verify(centerService, times(1)).getServiceCenterById(CENTER_ID);
		}
	
	    // 🆕 Test the forbidden access path coverage for getCenterById
		@Test
		void getCenterById_UnknownRole_ShouldReturnForbidden() throws Exception {
			mockMvc.perform(get("/api/v1/center/{centerId}", CENTER_ID).header("X-Role", "GUEST"))
					.andExpect(status().isForbidden()).andExpect(content().string("Access denied."));
			
			verify(centerService, never()).getServiceCenterById(anyInt());
		}
	
		@Test
		void deleteCenter_AdminRole_ShouldReturnOk() throws Exception {
			doNothing().when(centerService).deleteServiceCenterById(CENTER_ID);
			
			mockMvc.perform(delete("/api/v1/center/{centerId}", CENTER_ID)
					.header("X-User-Id", 1).header("X-Role", "ADMIN"))
					.andExpect(status().isOk()).andExpect(content().string("Deleted successfully."));
			
			verify(centerService, times(1)).deleteServiceCenterById(CENTER_ID);
		}
	
	    // 🆕 Test the forbidden access path coverage for deleteCenter
		@Test
		void deleteCenter_UserRole_ShouldReturnForbidden() throws Exception {
			mockMvc.perform(delete("/api/v1/center/{centerId}", CENTER_ID)
					.header("X-User-Id", 1).header("X-Role", "USER"))
					.andExpect(status().isForbidden()).andExpect(content().string("Access denied."));
			
			verify(centerService, never()).deleteServiceCenterById(anyInt());
		}
	
	
	
		@Test
		void addServiceType_AdminRole_ShouldReturnServiceTypeDto() throws Exception {
			when(typeService.addServiceType(any(ServiceTypeRequestDTO.class), eq(CENTER_ID))).thenReturn(typeResponseDto);
	
			mockMvc.perform(post("/api/v1/center/{centerId}/service", CENTER_ID)
					.header("X-User-Id", 1).header("X-Role", "ADMIN")
					.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(typeRequestDto)))
					.andExpect(status().isOk())
					.andExpect(content().contentType(MediaType.APPLICATION_JSON))
					.andExpect(jsonPath("$.serviceTypeId").value(TYPE_ID));
			
			verify(typeService, times(1)).addServiceType(any(), eq(CENTER_ID));
		}
	
	    // 🆕 Test the forbidden access path coverage for addServiceType
		@Test
		void addServiceType_UserRole_ShouldReturnForbidden() throws Exception {
			mockMvc.perform(post("/api/v1/center/{centerId}/service", CENTER_ID)
					.header("X-User-Id", 2).header("X-Role", "USER")
					.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(typeRequestDto)))
					.andExpect(status().isForbidden()).andExpect(content().string("Access denied."));
			
			verify(typeService, never()).addServiceType(any(), anyInt());
		}
	
		@Test
		void updateServiceType_AdminRole_ShouldReturnUpdatedServiceTypeDto() throws Exception {
			when(typeService.updateServiceType(eq(TYPE_ID), eq(CENTER_ID), any(ServiceTypeRequestDTO.class)))
					.thenReturn(typeResponseDto);
	
			mockMvc.perform(put("/api/v1/center/{centerId}/service/{typeId}", CENTER_ID, TYPE_ID)
					.header("X-User-Id", 1).header("X-Role", "ADMIN")
					.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(typeRequestDto)))
					.andExpect(status().isOk())
					.andExpect(content().contentType(MediaType.APPLICATION_JSON))
					.andExpect(jsonPath("$.serviceTypeId").value(TYPE_ID));
			
			verify(typeService, times(1)).updateServiceType(eq(TYPE_ID), eq(CENTER_ID), any());
		}
	
	    // 🆕 Test the forbidden access path coverage for updateServiceType
		@Test
		void updateServiceType_UserRole_ShouldReturnForbidden() throws Exception {
			mockMvc.perform(put("/api/v1/center/{centerId}/service/{typeId}", CENTER_ID, TYPE_ID)
					.header("X-User-Id", 2).header("X-Role", "USER")
					.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(typeRequestDto)))
					.andExpect(status().isForbidden()).andExpect(content().string("Access denied."));
			
			verify(typeService, never()).updateServiceType(anyInt(), anyInt(), any());
		}
	
	    // 🆕 Test the successful ADMIN path for getAllServiceTypes
		@Test
		void getAllServiceTypes_AdminRole_ShouldReturnList() throws Exception {
			List<ServiceTypeResponseDTO> mockList = List.of(typeResponseDto);
			when(typeService.getAllServiceTypes(CENTER_ID)).thenReturn(mockList);
	
			mockMvc.perform(get("/api/v1/center/{centerId}/service", CENTER_ID)
					.header("X-User-Id", 1).header("X-Role", "ADMIN"))
					.andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
					.andExpect(jsonPath("$.length()").value(1))
					.andExpect(jsonPath("$[0].serviceTypeId").value(TYPE_ID));
			
			verify(typeService, times(1)).getAllServiceTypes(CENTER_ID);
		}
	
	    // 🆕 Test the successful USER path for getAllServiceTypes
		@Test
		void getAllServiceTypes_UserRole_ShouldReturnList() throws Exception {
			List<ServiceTypeResponseDTO> mockList = List.of(typeResponseDto);
			when(typeService.getAllServiceTypes(CENTER_ID)).thenReturn(mockList);
	
			mockMvc.perform(get("/api/v1/center/{centerId}/service", CENTER_ID)
					.header("X-User-Id", 2).header("X-Role", "USER"))
					.andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON));
			
			verify(typeService, times(1)).getAllServiceTypes(CENTER_ID);
		}
		
	    // 🆕 Test the forbidden access path coverage for getAllServiceTypes
		@Test
		void getAllServiceTypes_UnknownRole_ShouldReturnForbidden() throws Exception {
			mockMvc.perform(get("/api/v1/center/{centerId}/service", CENTER_ID)
					.header("X-User-Id", 3).header("X-Role", "GUEST"))
					.andExpect(status().isForbidden()).andExpect(content().string("Access denied."));
			
			verify(typeService, never()).getAllServiceTypes(anyInt());
		}
	
	    // 🆕 Test the successful ADMIN path for getServiceTypeById
		@Test
		void getServiceTypeById_AdminRole_ShouldReturnOk() throws Exception {
			when(typeService.getServiceTypeById(TYPE_ID, CENTER_ID)).thenReturn(typeResponseDto);
	
			mockMvc.perform(get("/api/v1/center/{centerId}/service/{typeId}", CENTER_ID, TYPE_ID)
					.header("X-User-Id", 1).header("X-Role", "ADMIN"))
					.andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
					.andExpect(jsonPath("$.serviceTypeId").value(TYPE_ID));
			
			verify(typeService, times(1)).getServiceTypeById(TYPE_ID, CENTER_ID);
		}
	
		// 🆕 Test the successful USER path for getServiceTypeById
		@Test
		void getServiceTypeById_UserRole_ShouldReturnOk() throws Exception {
			when(typeService.getServiceTypeById(TYPE_ID, CENTER_ID)).thenReturn(typeResponseDto);
	
			mockMvc.perform(get("/api/v1/center/{centerId}/service/{typeId}", CENTER_ID, TYPE_ID)
					.header("X-User-Id", 2).header("X-Role", "USER"))
					.andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
					.andExpect(jsonPath("$.serviceTypeId").value(TYPE_ID));
			
			verify(typeService, times(1)).getServiceTypeById(TYPE_ID, CENTER_ID);
		}
	
	    // 🆕 Test the forbidden access path coverage for getServiceTypeById
		@Test
		void getServiceTypeById_UnknownRole_ShouldReturnForbidden() throws Exception {
			mockMvc.perform(get("/api/v1/center/{centerId}/service/{typeId}", CENTER_ID, TYPE_ID)
					.header("X-User-Id", 3).header("X-Role", "GUEST"))
					.andExpect(status().isForbidden()).andExpect(content().string("Access denied."));
			
			verify(typeService, never()).getServiceTypeById(anyInt(), anyInt());
		}
	
		@Test
		void deleteServiceType_AdminRole_ShouldReturnOk() throws Exception {
			when(typeService.deleteServiceTypeById(TYPE_ID, CENTER_ID)).thenReturn(true);
			
			mockMvc.perform(delete("/api/v1/center/{centerId}/service/{typeId}", CENTER_ID, TYPE_ID)
					.header("X-User-Id", 1).header("X-Role", "ADMIN"))
					.andExpect(status().isOk()).andExpect(content().string("Deleted successfully."));
			
			verify(typeService, times(1)).deleteServiceTypeById(TYPE_ID, CENTER_ID);
		}
		
	    // 🆕 Test the forbidden access path coverage for deleteServiceType
		@Test
		void deleteServiceType_UserRole_ShouldReturnForbidden() throws Exception {
			mockMvc.perform(delete("/api/v1/center/{centerId}/service/{typeId}", CENTER_ID, TYPE_ID)
					.header("X-User-Id", 2).header("X-Role", "USER"))
					.andExpect(status().isForbidden()).andExpect(content().string("Access denied."));
			
			verify(typeService, never()).deleteServiceTypeById(anyInt(), anyInt());
		}
	
		@Test
		void updateServiceTypeStatus_AdminRole_ShouldReturnOk() throws Exception {
			ServiceTypeStatusUpdateDTO requestDto = new ServiceTypeStatusUpdateDTO(Status.ACTIVE);
			when(typeService.updateServiceTypeStatus(eq(CENTER_ID), eq(TYPE_ID), eq(Status.ACTIVE)))
					.thenReturn(typeResponseDto);
					
			mockMvc.perform(patch("/api/v1/center/{centerId}/service/{typeId}/status", CENTER_ID, TYPE_ID)
					.header("X-Role", "ADMIN").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(requestDto)))
					.andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
					.andExpect(jsonPath("$.name").value("Oil Change"));
			
			verify(typeService, times(1)).updateServiceTypeStatus(eq(CENTER_ID), eq(TYPE_ID), eq(Status.ACTIVE));
		}
		
		@Test
		void updateServiceTypeStatus_AdminRole_ShouldSucceed() throws Exception {
		    ServiceTypeStatusUpdateDTO requestDto = new ServiceTypeStatusUpdateDTO(Status.ACTIVE);

		    // Create a mock response DTO
		    ServiceTypeResponseDTO responseDto = new ServiceTypeResponseDTO(
		        1,                          // serviceTypeId
		        "General Checkup",         // name
		        "Basic health check",      // description
		        500.0,                     // price
		        Status.ACTIVE,             // status
		        CENTER_ID                  // centerId
		    );

		    // Mock the service method
		    when(typeService.updateServiceTypeStatus(CENTER_ID, TYPE_ID, Status.ACTIVE))
		        .thenReturn(responseDto);

		    // Perform the request and verify the response
		    mockMvc.perform(patch("/api/v1/center/{centerId}/service/{typeId}/status", CENTER_ID, TYPE_ID)
		            .header("X-Role", "ADMIN")
		            .contentType(MediaType.APPLICATION_JSON)
		            .content(objectMapper.writeValueAsString(requestDto)))
		            .andExpect(status().isOk())
		            .andExpect(jsonPath("$.status").value("ACTIVE"))
		            .andExpect(jsonPath("$.serviceTypeId").value(1))
		            .andExpect(jsonPath("$.name").value("General Checkup"))
		            .andExpect(jsonPath("$.description").value("Basic health check"))
		            .andExpect(jsonPath("$.price").value(500.0))
		            .andExpect(jsonPath("$.centerId").value(CENTER_ID));

		    verify(typeService).updateServiceTypeStatus(CENTER_ID, TYPE_ID, Status.ACTIVE);
		}

	
		@Test
		void getServiceTypeInfo_AdminRole_ShouldReturnServiceTypeDto() throws Exception {
			when(typeService.getServiceTypeInfo(eq(CENTER_ID), eq(TYPE_ID))).thenReturn(typeInfoDto);
	
			mockMvc.perform(get("/api/v1/center/{centerId}/service/{typeId}/info", CENTER_ID, TYPE_ID)
					.header("X-Role", "ADMIN"))
					.andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
					.andExpect(jsonPath("$.name").value("Oil Change Info"));
					
			verify(typeService, times(1)).getServiceTypeInfo(CENTER_ID, TYPE_ID);
		}
		
	    // 🆕 Test the successful USER path for getServiceTypeInfo
		@Test
		void getServiceTypeInfo_UserRole_ShouldReturnServiceTypeDto() throws Exception {
			when(typeService.getServiceTypeInfo(eq(CENTER_ID), eq(TYPE_ID))).thenReturn(typeInfoDto);
	
			mockMvc.perform(get("/api/v1/center/{centerId}/service/{typeId}/info", CENTER_ID, TYPE_ID)
					.header("X-Role", "USER"))
					.andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
					.andExpect(jsonPath("$.name").value("Oil Change Info"));
					
			verify(typeService, times(1)).getServiceTypeInfo(CENTER_ID, TYPE_ID);
		}
	
	    // 🆕 Test the forbidden access path coverage for getServiceTypeInfo
		@Test
		void getServiceTypeInfo_UnknownRole_ShouldReturnForbidden() throws Exception {
			mockMvc.perform(get("/api/v1/center/{centerId}/service/{typeId}/info", CENTER_ID, TYPE_ID)
					.header("X-Role", "GUEST"))
					.andExpect(status().isForbidden()).andExpect(content().string("Access denied."));
					
			verify(typeService, never()).getServiceTypeInfo(anyInt(), anyInt());
		}
	}
 
 
