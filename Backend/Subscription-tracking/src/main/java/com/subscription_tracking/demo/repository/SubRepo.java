package com.subscription_tracking.demo.repository;

import com.subscription_tracking.demo.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubRepo extends JpaRepository<Subscription,Long> {
    List<Subscription> findByUsername(String username);

    List<Subscription> findByUserId(long id);
}
