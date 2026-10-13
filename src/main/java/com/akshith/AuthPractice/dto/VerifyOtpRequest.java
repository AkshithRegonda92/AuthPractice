package com.akshith.AuthPractice.dto;

public class VerifyOtpRequest
{
    private String email;
    private String otp;

    public String getEmail(){
        return this.email;
    }

    public String getOtp(){
        return this.otp;
    }

    public void setEmail(String email){
        this.email = email;
    }

    public void setOtp(){
        this.otp = otp;
    }

}
