package com.medikart.controller;

import com.medikart.dto.ChangePasswordRequest;
import com.medikart.dto.UpdateProfileRequest;
import com.medikart.dto.UserResponse;
import com.medikart.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public UserResponse getCurrentUser() {

        return userService.getCurrentUser();
    }

    @PutMapping("/update")
    public UserResponse updateProfile(
            @Valid @RequestBody UpdateProfileRequest request
    ) {

        return userService.updateProfile(request);
    }

    @PutMapping("/change-password")
    public String changePassword(
            @Valid @RequestBody ChangePasswordRequest request
    ) {

        return userService.changePassword(request);
    }
}