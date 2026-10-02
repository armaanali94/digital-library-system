package com.library.digitallibrarysystem.service;

import com.library.digitallibrarysystem.entity.User;
import com.library.digitallibrarysystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User registerUser(User user) {
        user.setRole("student");
        return userRepository.save(user);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public String generateOtp(String email) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            return null;
        }

        Random random = new Random();

        int otpNumber = random.nextInt(900000) + 100000;

        String otp = String.valueOf(otpNumber);

        LocalDateTime expiryTime =
                LocalDateTime.now().plusMinutes(10);

        user.setOtpCode(otp);
        user.setOtpExpiry(expiryTime);

        userRepository.save(user);

        return otp;
    }

    public String resetPassword(String email,
                                String otp,
                                String newPassword) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            return "User not found";
        }

        if (user.getOtpCode() == null) {
            return "Invalid OTP";
        }

        if (user.getOtpCode().equals(otp) == false) {
            return "Invalid OTP";
        }

        if (user.getOtpExpiry() == null) {
            return "OTP has expired";
        }

        LocalDateTime currentTime =
                LocalDateTime.now();

        if (user.getOtpExpiry().isBefore(currentTime)) {
            return "OTP has expired";
        }

        user.setPassword(newPassword);
        user.setOtpCode(null);
        user.setOtpExpiry(null);

        userRepository.save(user);

        return "Password reset successful";
    }
}