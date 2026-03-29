package com.subscription_tracking.demo.controller;

import com.subscription_tracking.demo.DTO.ApiResponse;
import com.subscription_tracking.demo.DTO.SubscriptionRequestDTO;
import com.subscription_tracking.demo.DTO.SubscriptionResponseDTO;
import com.subscription_tracking.demo.service.SubtrackService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SubtrackController {

    private final SubtrackService subtrackService;

    public SubtrackController(SubtrackService subtrackService) {
        this.subtrackService = subtrackService;
    }
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/subscriptions")
    public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> postCont(
            @Valid @RequestBody SubscriptionRequestDTO sub,
            Authentication authentication) {
        String username = authentication.getName();
        SubscriptionResponseDTO saved = subtrackService.postSer(sub, username);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, saved, "Subscription created successfully"));
    }
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/subscriptions")
    public ResponseEntity<ApiResponse<List<SubscriptionResponseDTO>>> getCont(
            Authentication authentication) {
        String username = authentication.getName();
        List<SubscriptionResponseDTO> list = subtrackService.getAllsub(username);
        return ResponseEntity.ok(new ApiResponse<>(true, list, "Subscriptions fetched successfully"));
    }
    @PreAuthorize("hasRole('USER')")
    @PutMapping("/subscriptions/{id}")
    public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> updCont(
            @Valid @RequestBody SubscriptionRequestDTO sub,
            @PathVariable Long id,
            Authentication authentication) {
        String username = authentication.getName();
        SubscriptionResponseDTO updated = subtrackService.updSer(sub, id, username);
        return ResponseEntity.ok(new ApiResponse<>(true, updated, "Subscription updated successfully"));
    }
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/subscriptions/{id}")
    public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> getASub(
            @PathVariable Long id,
            Authentication authentication) {
        String username = authentication.getName();
        SubscriptionResponseDTO sub = subtrackService.getOneSub(id, username);
        return ResponseEntity.ok(new ApiResponse<>(true, sub, "Subscription fetched successfully"));
    }
    @PreAuthorize("hasRole('USER')")
    @DeleteMapping("/subscriptions/{id}")
    public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> delASub(
            @PathVariable Long id,
            Authentication authentication) {
        String username = authentication.getName();
        SubscriptionResponseDTO deleted = subtrackService.delSub(id, username);
        return ResponseEntity.ok(new ApiResponse<>(true, deleted, "Subscription deleted successfully"));
    }
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/subscriptions/total")
    public ResponseEntity<ApiResponse<Double>> getTotal(Authentication authentication) {
        String username = authentication.getName();
        Double total = subtrackService.getTotal(username);
        return ResponseEntity.ok(new ApiResponse<>(true, total, "Total calculated successfully"));
    }
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/subscriptions/active")
    public ResponseEntity<ApiResponse<List<SubscriptionResponseDTO>>> getActive(
            Authentication authentication) {
        String username = authentication.getName();
        List<SubscriptionResponseDTO> list = subtrackService.getActive(username);
        return ResponseEntity.ok(new ApiResponse<>(true, list, "Active subscriptions fetched"));
    }
}
