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


import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class SubtrackService
{
    private final SubRepo subRepo;
    private final UserRepo userRepo;

    public SubtrackService(SubRepo subRepo, UserRepo userRepo) {
        this.subRepo = subRepo;
        this.userRepo = userRepo;
    }

    public SubscriptionResponseDTO postSer(SubscriptionRequestDTO sub,String username) {
        Subscription saved=subRepo.save(mapToEntity(sub,username));
        return mapToResponse(saved);
    }

    public List<SubscriptionResponseDTO> getAllsub(String username)
    {
        User user=userRepo.findByUsername(username).orElseThrow(()->new ResourceNotFoundException("user not found"));
        List<Subscription> sublist=subRepo.findByUserId(user.getId());
        return sublist.stream().map(this::mapToResponse).toList();
    }

    public SubscriptionResponseDTO updSer(SubscriptionRequestDTO sub, Long id, String name)
    {
        Subscription old=subRepo.findById(id).orElseThrow(()->new ResourceNotFoundException("sub not found"));
        User user=userRepo.findByUsername(name).orElseThrow(()->new ResourceNotFoundException("user not found"));
        if(!user.getId().equals(old.getUser().getId())){
            throw new UnauthorizedException("Access denied: you do not own this subscription");
        }
        old.setName(sub.getName());
        old.setPrice(sub.getPrice());
        old.setBillingType(sub.getBillingType());

        Subscription updated= subRepo.save(old);
        return mapToResponse(updated);
    }

    public SubscriptionResponseDTO getOneSub(Long id, String name)
    {
        Subscription subscription=subRepo.findById(id).orElseThrow(()->new ResourceNotFoundException("Subscription not found"));
        User user=userRepo.findByUsername(name).orElseThrow(()->new ResourceNotFoundException("User not found"));
        if(!subscription.getUser().getId().equals(user.getId())){
            throw new UnauthorizedException("Access denied");
        }
        return mapToResponse(subscription);
    }

    public SubscriptionResponseDTO delSub(Long id, String name)
    {
        User user=userRepo.findByUsername(name).orElseThrow(()->new ResourceNotFoundException("User not found"));
        Subscription subscription=subRepo.findById(id).orElseThrow(()->new ResourceNotFoundException("Subscription not found"));

        if(!subscription.getUser().getId().equals(user.getId())){
            throw new UnauthorizedException("Access denied");
        }
        subRepo.deleteById(id);
        return mapToResponse(subscription);
    }







    public Subscription mapToEntity(SubscriptionRequestDTO subreq,String username){
        Subscription newSub=new Subscription();
        newSub.setName(subreq.getName());
        newSub.setPrice(subreq.getPrice());
        newSub.setBillingType(subreq.getBillingType());
        newSub.setStartDate(subreq.getStartDate());
        User user=userRepo.findByUsername(username).orElseThrow(()->new RuntimeException("user not found"));
        newSub.setUser(user);
        return newSub;
    }
    public SubscriptionResponseDTO mapToResponse(Subscription sub){
        SubscriptionResponseDTO newSubRes=new SubscriptionResponseDTO();
        newSubRes.setName(sub.getName());
        newSubRes.setPrice(sub.getPrice());
        newSubRes.setBillingType(sub.getBillingType());
        newSubRes.setStatus(getStatus(sub));
        newSubRes.setStartDate(sub.getStartDate());
        return newSubRes;
    }

    public Status getStatus(Subscription sub){
        LocalDate exp;
        if(sub.getBillingType()== BillingType.MONTHLY){
            exp=sub.getStartDate().plusMonths(1);
        } else {
            exp = sub.getStartDate().plusYears(1);
        }
        return LocalDate.now().isBefore(exp)?Status.ACTIVE:Status.EXPIRED;
    }


    public double getTotal(String username)
    {
        double total=0.0;
        Optional<User> user=userRepo.findByUsername(username);
        User mapperduser;
        if(user.isPresent()){
            mapperduser=user.get();
        }else{
            throw new ResourceNotFoundException("User not found");
        }
        List<Subscription> list=subRepo.findByUserId(mapperduser.getId());
        for(Subscription sub:list){
            if(getStatus(sub)==Status.ACTIVE){
                if (sub.getBillingType() == BillingType.MONTHLY) {
                    total += sub.getPrice();
                } else {
                    total += sub.getPrice() / 12;
                }
            }
        }
        return total;
    }

    public List<SubscriptionResponseDTO> getActive(String name)
    {
        User user=userRepo.findByUsername(name).orElseThrow(()->new ResourceNotFoundException("User not found"));
        List<Subscription> sublist=subRepo.findByUserId(user.getId());
        return sublist.stream()
                .filter(sub->getStatus(sub)==Status.ACTIVE)
                .map(this::mapToResponse).toList();
    }
}
