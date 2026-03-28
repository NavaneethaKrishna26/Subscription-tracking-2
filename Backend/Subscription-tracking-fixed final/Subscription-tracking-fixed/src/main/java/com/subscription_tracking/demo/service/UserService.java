package com.subscription_tracking.demo.service;

import com.subscription_tracking.demo.entity.Role;
import com.subscription_tracking.demo.entity.User;
import com.subscription_tracking.demo.repository.UserRepo;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepo repo;

    public UserService(UserRepo repo) { this.repo = repo; }

    public void promoteToAdmin(Long id) {
        User user = repo.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found: " + id));

        user.setRole(Role.ROLE_ADMIN);
        repo.save(user);
    }

    public void promoteToUser(Long id) {
        User user = repo.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found: " + id));

        user.setRole(Role.ROLE_USER);
        repo.save(user);
    }
}

