package com.subscription_tracking.demo.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FIX: unique = true enforces DB-level uniqueness, preventing duplicate usernames
    // even under concurrent registration requests
    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Subscription> subscriptionList;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Role role;
}
