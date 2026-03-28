package com.subscription_tracking.demo.DTO;

import com.subscription_tracking.demo.entity.BillingType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SubscriptionRequestDTO
{
    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Price is required")   // FIX: @NotBlank only works on String; use @NotNull for Double
    @Positive(message = "Price must be positive")
    private Double price;

    @NotNull(message = "Billing type is required")  // FIX: @NotBlank only works on String; use @NotNull for enum
    private BillingType billingType;

    @NotNull(message = "Start date is required")    // FIX: null startDate caused NPE in getStatus()
    @PastOrPresent(message = "Start date cannot be in the future")
    private LocalDate startDate;
}
