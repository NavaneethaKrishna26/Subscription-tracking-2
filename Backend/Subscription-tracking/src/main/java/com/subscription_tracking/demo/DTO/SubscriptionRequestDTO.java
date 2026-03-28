package com.subscription_tracking.demo.DTO;

import com.subscription_tracking.demo.entity.BillingType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class SubscriptionRequestDTO
{
    @NotBlank(message="Name is required")
    private String name;
    @Positive
    @NotBlank(message="Price is required")
    private Double price;
    @NotBlank(message="Bill Type is required")
    private BillingType billingType;

}
