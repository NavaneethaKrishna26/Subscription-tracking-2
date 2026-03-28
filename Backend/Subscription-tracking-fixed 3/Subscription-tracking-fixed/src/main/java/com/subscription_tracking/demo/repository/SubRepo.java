package com.subscription_tracking.demo.repository;

import com.subscription_tracking.demo.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubRepo extends JpaRepository<Subscription, Long> {
    // FIX: use Long (wrapper) to match User.id type, avoids unboxing surprises
    List<Subscription> findByUserId(Long id);
}
