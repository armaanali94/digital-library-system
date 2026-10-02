package com.library.digitallibrarysystem.controller;

import com.library.digitallibrarysystem.entity.User;
import com.library.digitallibrarysystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public User registerUser(@RequestBody User user) {
        return userService.registerUser(user);
    }

    @PostMapping("/login")
    public HashMap<String, Object> loginUser(@RequestBody User loginRequest) {

        HashMap<String, Object> response = new HashMap<>();

        String email = loginRequest.getEmail();
        String password = loginRequest.getPassword();

        User existingUser = userService.findByEmail(email);

        if (existingUser == null) {
            response.put("success", false);
            response.put("message", "User not found");

            return response;
        }

        String savedPassword = existingUser.getPassword();

        if (savedPassword.equals(password)) {
            response.put("success", true);
            response.put("message", "Login successful");
            response.put("id", existingUser.getId());
            response.put("name", existingUser.getName());
            response.put("role", existingUser.getRole());
        } else {
            response.put("success", false);
            response.put("message", "Incorrect password");
        }

        return response;
    }

    @GetMapping("/all")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @PostMapping("/forgot-password")
    public HashMap<String, Object> forgotPassword(
            @RequestBody HashMap<String, String> request) {

        HashMap<String, Object> response = new HashMap<>();

        String email = request.get("email");

        String otp = userService.generateOtp(email);

        if (otp == null) {
            response.put("success", false);
            response.put("message", "No account found with this email");
        } else {
            response.put("success", true);
            response.put("message", "OTP generated successfully");
            response.put("otp", otp);
        }

        return response;
    }

    @PostMapping("/reset-password")
    public HashMap<String, Object> resetPassword(
            @RequestBody HashMap<String, String> request) {

        HashMap<String, Object> response = new HashMap<>();

        String email = request.get("email");
        String otp = request.get("otp");
        String newPassword = request.get("newPassword");

        String result =
                userService.resetPassword(email, otp, newPassword);

        if (result.equals("Password reset successful")) {
            response.put("success", true);
        } else {
            response.put("success", false);
        }

        response.put("message", result);

        return response;
    }
}