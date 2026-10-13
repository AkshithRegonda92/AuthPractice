package com.akshith.AuthPractice.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService
{

    private final EmailService emailService;
    private final SecureRandom random = new SecureRandom();

    private final Set<String> verifiedEmails = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<String,OtpData> otpStorage = new ConcurrentHashMap<>();

    private static class OtpData{
        String otp;
        long expiryTime;

        OtpData(String otp,long expiryTime){
            this.otp = otp;
            this.expiryTime = expiryTime;
        }
    }

    public OtpService(EmailService emailService){
        this.emailService = emailService;
    }

    public String generateOtp(String email){
        String otp = String.format("%06d", random.nextInt(1000000));

        long expiryTime = System.currentTimeMillis() + (5*60*1000);
        otpStorage.put(email,new OtpData(otp, expiryTime));


        return otp;
    }

    public void sendOtp(String email) {

        String otp = generateOtp(email);

        emailService.sendEmail(
                email,
                "Email Verification OTP",
                "Your OTP is " + otp
                        + ". It is valid for 5 minutes."
        );
    }

    public boolean verifyOtp(String email,String otp){
        OtpData data = otpStorage.get(email);

        if(data == null){
            return false;
        }

        if(System.currentTimeMillis() > data.expiryTime){
            otpStorage.remove(email);
            return false;
        }

        if(data.otp.equals(otp)){
            otpStorage.remove(email);
            verifiedEmails.add(email);
            return true;
        }

        return false;
    }

    public boolean isEmailVerified(String email){
        return verifiedEmails.contains(email);
    }

    public void removeVerifiedEmail(String email){
        verifiedEmails.remove(email);
    }
}
