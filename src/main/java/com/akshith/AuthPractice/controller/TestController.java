package com.akshith.AuthPractice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController
{
    @GetMapping("/test")
    public String greet(){
        return "Hi from the controller!!";
    }
}
