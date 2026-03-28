package com.subscription_tracking.demo.ExceptionHandle;

public class UserAlreadyExistsException extends RuntimeException
{
    public UserAlreadyExistsException(String username){
        super("User already exists: "+ username);
    }
}
