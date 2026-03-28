package com.subscription_tracking.demo.DTO;

import com.subscription_tracking.demo.entity.BillingType;
import com.subscription_tracking.demo.entity.Status;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SubscriptionResponseDTO {
    private Long id;          // FIX: added so callers know the subscription ID for PUT/DELETE
    private String username;  // FIX: added so response confirms which user owns this
    private String name;
    private Double price;
    private BillingType billingType;
    private Status status;
    private LocalDate startDate;
}
