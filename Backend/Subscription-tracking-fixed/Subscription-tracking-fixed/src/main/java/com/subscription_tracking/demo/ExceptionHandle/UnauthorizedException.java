package com.subscription_tracking.demo.ExceptionHandle;

public class UnauthorizedException extends RuntimeException{
    public UnauthorizedException(String msg){
        super(msg);
    }
}
