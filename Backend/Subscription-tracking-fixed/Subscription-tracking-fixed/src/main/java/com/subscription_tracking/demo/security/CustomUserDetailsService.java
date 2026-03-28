package com.subscription_tracking.demo.security;

import com.subscription_tracking.demo.ExceptionHandle.ResourceNotFoundException;
import com.subscription_tracking.demo.entity.User;
import com.subscription_tracking.demo.repository.UserRepo;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepo userRepo;

    public CustomUserDetailsService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        User user=userRepo.findByUsername(username).orElseThrow(()->new ResourceNotFoundException("User is not found"));
        return new CustomUserDetails(user);
    }
}
