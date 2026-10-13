package com.akshith.AuthPractice.model;

public class User
{
    private int userId;
    private String name;
    private String email;
    private String passwordHash;
    private String role;
    private boolean email_verified;

    public String getRole(){
        return role;
    }

    public void setRole(String role){
        this.role = role;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public boolean isEmailVerified(){
        return this.email_verified;
    }

    public void setEmailVerified(){
        this.email_verified = email_verified;
    }


}
