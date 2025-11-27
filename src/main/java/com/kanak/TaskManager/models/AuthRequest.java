package com.kanak.TaskManager.models;

// This class defines the structure for what the user is going to send us
public class AuthRequest {
    private String email;  // Changed from username to email
    private String password;

    public AuthRequest() {
        // default constructor for serialization
    }

    public AuthRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Keep getUsername() for backward compatibility (returns email)
    public String getUsername() {
        return email;
    }

    // Keep setUsername() for backward compatibility (sets email)
    public void setUsername(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
