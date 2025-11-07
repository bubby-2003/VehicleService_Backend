package com.cts.dto;
 
import com.cts.enums.AuthRole;
import com.cts.enums.Status;

import lombok.*;
 
@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {
	private int id;
    private String email;
    private AuthRole role;
    private Status status;
}
 
 