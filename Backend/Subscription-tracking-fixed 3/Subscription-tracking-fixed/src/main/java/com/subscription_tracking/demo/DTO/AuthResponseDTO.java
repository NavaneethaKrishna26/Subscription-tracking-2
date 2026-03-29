package com.subscription_tracking.demo.DTO;

import lombok.Data;

@Data// @Data is important for dto
public class AuthResponseDTO
{
    private String token;

    public AuthResponseDTO(String token)
    {
        this.token=token;
    }
}
