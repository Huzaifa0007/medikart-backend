package com.medikart.service;

import com.medikart.dto.ChangePasswordRequest;
import com.medikart.dto.UpdateProfileRequest;
import com.medikart.dto.UserResponse;

public interface UserService {

    UserResponse getCurrentUser();

    UserResponse updateProfile(UpdateProfileRequest request);

    String changePassword(ChangePasswordRequest request);
}