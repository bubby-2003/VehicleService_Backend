package com.cts.pojos;


import com.cts.enums.AuthRole;

import lombok.Data;

@Data
public class Auth {	 
	

	private Integer id; 
	 
   private String email;
   
   private AuthRole role;


}
