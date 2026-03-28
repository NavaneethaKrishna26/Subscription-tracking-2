package com.subscription_tracking.demo.repository;

import com.subscription_tracking.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface UserRepo extends JpaRepository<User,Long> {
     Optional<User> findByUsername(String username);
}
