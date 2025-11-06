package com.cts.dto;
 
import com.cts.enums.AuthRole;
import lombok.*;
 
@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {
	private int id;
    private String email;
    private AuthRole role;
}
 
 