package com.subscription_tracking.demo.service;

import com.subscription_tracking.demo.DTO.AuthRequestDTO;
import com.subscription_tracking.demo.DTO.AuthResponseDTO;
import com.subscription_tracking.demo.ExceptionHandle.UserAlreadyExistsException;
import com.subscription_tracking.demo.entity.Role;
import com.subscription_tracking.demo.entity.User;
import com.subscription_tracking.demo.repository.UserRepo;
import com.subscription_tracking.demo.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepo repo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtService;
    private final AuthenticationManager authManager;

    public AuthService(UserRepo repo,
                       PasswordEncoder encoder,
                       JwtUtil jwtService,
                       AuthenticationManager authManager) {
        this.repo       = repo;
        this.encoder    = encoder;
        this.jwtService = jwtService;
        this.authManager = authManager;
    }

    // FIX: @Transactional ensures the findByUsername check and save are atomic,
    // preventing duplicate user creation under concurrent requests.
    // The unique constraint on User.username is the final DB-level safety net.
    @Transactional
    public AuthResponseDTO register(AuthRequestDTO req) {
        if (repo.findByUsername(req.getUsername()).isPresent()) {
            throw new UserAlreadyExistsException(req.getUsername());
        }
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setRole(Role.ROLE_USER);
        repo.save(user);
        return new AuthResponseDTO(jwtService.generateToken(user.getUsername()));
    }

    public AuthResponseDTO login(AuthRequestDTO req) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
        return new AuthResponseDTO(jwtService.generateToken(req.getUsername()));
    }
}
