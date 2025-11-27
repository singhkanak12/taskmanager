package com.kanak.TaskManager.controllers;

import com.kanak.TaskManager.models.AuthProvider;
import com.kanak.TaskManager.models.AppUser;
import com.kanak.TaskManager.repositories.UserRepository;
import com.kanak.TaskManager.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class UserController {
    private final UserService userService;
    private final UserRepository userRepository;

    public UserController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    // Public registration endpoint - no authentication required
    @RequestMapping(method = RequestMethod.POST, value = "/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> registrationData) {
        String email = registrationData.get("email");
        String password = registrationData.get("password");
        String name = registrationData.get("name");

        // Validate input
        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Email is required");
        }
        if (password == null || password.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Password is required");
        }

        // Validate email format (supports .in, .com, .co.in, etc.)
        // Pattern explanation:
        // - Local part: alphanumeric + dots, hyphens, underscores, plus, ampersand, asterisk
        // - @ symbol
        // - Domain: one or more domain segments (like "something" or "co")
        // - TLD: 2-7 letters (supports .in, .com, .org, .co.in, etc.)
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}$";
        if (!email.matches(emailRegex)) {
            return ResponseEntity.badRequest().body("Invalid email format. Please use a valid email address (e.g., user@example.com or user@something.in)");
        }

        // Check if email already exists
        Optional<AppUser> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already exists");
        }

        // Create new user with default values
        AppUser newUser = new AppUser();
        newUser.setEmail(email);
        newUser.setPassword(password);
        newUser.setName(name != null ? name : email.split("@")[0]); // Use email prefix as name if not provided
        
        // Automatically assign ADMIN role if email ends with @admin.in or @admin.com
        if (email.toLowerCase().endsWith("@admin.in") || email.toLowerCase().endsWith("@admin.com")) {
            newUser.setRole("ROLE_ADMIN");
        } else {
            newUser.setRole("ROLE_USER"); // Default role for regular users
        }
        
        newUser.setProvider(AuthProvider.local); // Default provider
        newUser.setActive(true); // Active by default

        Long userId = userService.addUser(newUser);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User registered successfully");
        response.put("userId", userId);
        response.put("email", email);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @RequestMapping(method = RequestMethod.GET, value = "/users")
    public List<AppUser> getUsers(){
        return userService.getUsers();
    }

    @RequestMapping(method = RequestMethod.POST, value = "/users")
    public Long addUser(@RequestBody AppUser appUser){
        return userService.addUser(appUser);
    }

    @RequestMapping(method = RequestMethod.PUT, value = "/users/{user_id}")
    public void updateUser(@RequestBody AppUser appUser, @PathVariable Long user_id){
        userService.updateUser(user_id, appUser);
    }

    @RequestMapping(method = RequestMethod.DELETE, value = "/users/{user_id}")
    public void updateUser(@PathVariable Long user_id){
        userService.deleteUser(user_id);
    }




}
