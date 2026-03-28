package com.subscription_tracking.demo.service;

import com.subscription_tracking.demo.DTO.SubscriptionRequestDTO;
import com.subscription_tracking.demo.DTO.SubscriptionResponseDTO;
import com.subscription_tracking.demo.ExceptionHandle.ResourceNotFoundException;
import com.subscription_tracking.demo.ExceptionHandle.UnauthorizedException;
import com.subscription_tracking.demo.entity.BillingType;
import com.subscription_tracking.demo.entity.Status;
import com.subscription_tracking.demo.entity.Subscription;
import com.subscription_tracking.demo.entity.User;
import com.subscription_tracking.demo.repository.SubRepo;
import com.subscription_tracking.demo.repository.UserRepo;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class SubtrackService {

    private final SubRepo subRepo;
    private final UserRepo userRepo;

    public SubtrackService(SubRepo subRepo, UserRepo userRepo) {
        this.subRepo = subRepo;
        this.userRepo = userRepo;
    }

    public SubscriptionResponseDTO postSer(SubscriptionRequestDTO sub, String username) {
        Subscription saved = subRepo.save(mapToEntity(sub, username));
        return mapToResponse(saved);
    }

    public List<SubscriptionResponseDTO> getAllsub(String username) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return subRepo.findByUserId(user.getId())
                .stream().map(this::mapToResponse).toList();
    }

    public SubscriptionResponseDTO updSer(SubscriptionRequestDTO sub, Long id, String name) {
        Subscription old = subRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        User user = userRepo.findByUsername(name)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.getId().equals(old.getUser().getId())) {
            throw new UnauthorizedException("Access denied: you do not own this subscription");
        }

        old.setName(sub.getName());
        old.setPrice(sub.getPrice());
        old.setBillingType(sub.getBillingType());
        old.setStartDate(sub.getStartDate()); // FIX: startDate was never updated on PUT

        return mapToResponse(subRepo.save(old));
    }

    public SubscriptionResponseDTO getOneSub(Long id, String name) {
        Subscription subscription = subRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        User user = userRepo.findByUsername(name)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!subscription.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("Access denied");
        }
        return mapToResponse(subscription);
    }

    public SubscriptionResponseDTO delSub(Long id, String name) {
        User user = userRepo.findByUsername(name)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Subscription subscription = subRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        if (!subscription.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("Access denied");
        }
        subRepo.deleteById(id);
        return mapToResponse(subscription);
    }

    public double getTotal(String username) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return subRepo.findByUserId(user.getId()).stream()
                .filter(sub -> getStatus(sub) == Status.ACTIVE)
                .mapToDouble(sub -> sub.getBillingType() == BillingType.MONTHLY
                        ? sub.getPrice()
                        : sub.getPrice() / 12)
                .sum();
    }

    public List<SubscriptionResponseDTO> getActive(String name) {
        User user = userRepo.findByUsername(name)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return subRepo.findByUserId(user.getId()).stream()
                .filter(sub -> getStatus(sub) == Status.ACTIVE)
                .map(this::mapToResponse).toList();
    }

    private Subscription mapToEntity(SubscriptionRequestDTO subreq, String username) {
        // FIX: was throwing generic RuntimeException — now throws ResourceNotFoundException
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Subscription newSub = new Subscription();
        newSub.setName(subreq.getName());
        newSub.setPrice(subreq.getPrice());
        newSub.setBillingType(subreq.getBillingType());
        newSub.setStartDate(subreq.getStartDate());
        newSub.setUser(user);
        return newSub;
    }

    private SubscriptionResponseDTO mapToResponse(Subscription sub) {
        SubscriptionResponseDTO dto = new SubscriptionResponseDTO();
        dto.setId(sub.getId());
        dto.setUsername(sub.getUser().getUsername());
        dto.setName(sub.getName());
        dto.setPrice(sub.getPrice());
        dto.setBillingType(sub.getBillingType());
        dto.setStatus(getStatus(sub));
        dto.setStartDate(sub.getStartDate());
        return dto;
    }

    public Status getStatus(Subscription sub) {
        LocalDate exp = sub.getBillingType() == BillingType.MONTHLY
                ? sub.getStartDate().plusMonths(1)
                : sub.getStartDate().plusYears(1);
        return LocalDate.now().isBefore(exp) ? Status.ACTIVE : Status.EXPIRED;
    }
}
