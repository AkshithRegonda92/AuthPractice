package com.akshith.AuthPractice.controller;

import com.akshith.AuthPractice.dto.EmailRequest;
import com.akshith.AuthPractice.dto.LoginRequest;
import com.akshith.AuthPractice.dto.RegisterRequest;
import com.akshith.AuthPractice.dto.VerifyOtpRequest;
import com.akshith.AuthPractice.model.User;
import com.akshith.AuthPractice.repository.UserRepository;
import com.akshith.AuthPractice.service.OtpService;
import com.akshith.AuthPractice.service.PasswordService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.ResponseEntity.status;

@RestController
public class AuthController
{
    private final UserRepository userRepository;
    private final PasswordService  passwordService;
    private final OtpService otpService;

    public AuthController(UserRepository userRepository,PasswordService passwordService,OtpService otpService){
        this.userRepository = userRepository;
        this.passwordService = passwordService;
        this.otpService = otpService;
    }



    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request){

        String email = request.getEmail();

        if(!otpService.isEmailVerified(email)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Please verify your email before registering..");
        }




       String passwordHash = passwordService.hashPassword(request.getPassword());

       int rowsInserted = userRepository.saveUser(
               request.getName(),
               request.getEmail(),
               passwordHash,
               true
       );

       if(rowsInserted == 1) {
           otpService.removeVerifiedEmail(email);
           return ResponseEntity.ok("Registration successful");
       }

       else{
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                   .body("Registration failed");
       }
    }

    @PostMapping("/login")

    public ResponseEntity<User> login(@RequestBody LoginRequest request, HttpSession session,HttpServletRequest req){
        User user = userRepository.findByEmail(request.getEmail());

        if(user == null  || !passwordService.verifyPassword(request.getPassword(), user.getPasswordHash())){
            return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
                    .body(user);
        }else{
            req.changeSessionId();
            session.setAttribute("loggedInUserId",user.getUserId());
            return ResponseEntity.ok(user);
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<String> profile(HttpSession session){

        long time = System.currentTimeMillis();
        System.out.println("Current time: " + time);
        System.out.println("PROFILE session ID: " +
                (session != null ? session.getId() : "null"));
        //System.out.println("Session iD: " + session.getId());
        System.out.println("Loggedin user id: " + session.getAttribute("loggedInUserId"));

        Object userId = session.getAttribute("loggedInUserId");

        if(userId == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in first");
        }else{
            return  ResponseEntity.ok("LoggedinUserId: " + userId);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request){

         HttpSession session = request.getSession(false);
         System.out.println("LOGOUT session ID: " +
                (session != null ? session.getId() : "null"));



        System.out.println("Session: exists: " + (session!=null));
        if(session == null || session.getAttribute("loggedInUserId") == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("You are not logged in");
        }

        session.invalidate();

        return ResponseEntity.ok("Logout successful!!");

    }


    @GetMapping("/admin")
    public ResponseEntity<String> admin(HttpSession session){
        Object userId = session.getAttribute("loggedInUserId");

        System.out.println("ADMIN session id: " + session.getId());
        System.out.println("Logged in user id: " + userId);
        if(userId == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("You are not logged in!");
        }

        String role = userRepository.findRoleById((Integer) userId);

        if(!"ADMIN".equals(role)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("This is for admins only!!");
        }

        return ResponseEntity.ok("Welcome to the admins dashboard!!!!");
    }

    @PostMapping("/send-otp")

    public ResponseEntity<String> sendOtp(@RequestBody EmailRequest request){
        String email = request.getEmail();

        if(email == null || email.isBlank()){
            return ResponseEntity.badRequest()
                    .body("Email is required!!");
        }

        otpService.sendOtp(email);

        return ResponseEntity.ok("OTP Sent successfully!!");
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestBody VerifyOtpRequest request){
        boolean valid = otpService.verifyOtp(request.getEmail(),request.getOtp());

        if(!valid){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid or Expired OTP");
        }

         return ResponseEntity.ok("Email Verified successfully!!");

    }


}
