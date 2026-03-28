package com.subscription_tracking.demo.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AuthRequestDTO
{
    @NotBlank(message = "username is required")
    @Size(min=3,max=50,message = "Username must be 3-20 characters")
    private String username;

    @NotBlank(message = "password is required")
    @Size(min=6,message = "Password must be at least 6 characters")
    private String password;
}
