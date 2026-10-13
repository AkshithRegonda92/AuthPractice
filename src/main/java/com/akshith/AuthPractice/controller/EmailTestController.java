package com.akshith.AuthPractice.controller;

import com.akshith.AuthPractice.service.EmailService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmailTestController
{
    private final EmailService emailService;

    public EmailTestController(EmailService emailService){
        this.emailService = emailService;
    }

    @GetMapping("/test-email")
    public String testEmail(@RequestParam String to){
        emailService.sendEmail(
                to,
                "Spring Boot Email test",
                "Hurrah!! I am sending the emails !!!"
        );

        return "Test Email sent successfully";
    }
}
