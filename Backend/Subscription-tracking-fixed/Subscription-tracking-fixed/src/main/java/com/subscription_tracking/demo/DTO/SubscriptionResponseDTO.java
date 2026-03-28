package com.subscription_tracking.demo.DTO;

import com.subscription_tracking.demo.entity.BillingType;
import com.subscription_tracking.demo.entity.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SubscriptionResponseDTO {
    private String name;
    private Double price;
    private BillingType billingType;
    private Status status;
    private LocalDate startDate;
}
