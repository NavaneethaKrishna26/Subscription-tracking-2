package com.subscription_tracking.demo.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name="subscription")
@Data
public class Subscription
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private BillingType billingType;

    @Column(nullable = false)
    private LocalDate startDate;

    @ManyToOne
    @JoinColumn(name="user_id")
    private User user;

}
