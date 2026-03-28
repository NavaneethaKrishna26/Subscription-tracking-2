package com.subscription_tracking.demo.controller;

import com.subscription_tracking.demo.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/promote/{id}")
    public ResponseEntity<String> promote(@PathVariable Long id) {
        userService.promoteToAdmin(id);
        return ResponseEntity.ok("User promoted to ADMIN");
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/depromote/{id}")
    public ResponseEntity<String> depromote(@PathVariable Long id) {
        userService.promoteToUser(id);
        return ResponseEntity.ok("User Depromoted to user");
    }
}
