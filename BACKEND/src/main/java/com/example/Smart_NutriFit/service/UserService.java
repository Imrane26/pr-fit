package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.UpdateUserProfileRequest;
import com.example.Smart_NutriFit.dto.response.UserProfileResponse;

public interface UserService {

    UserProfileResponse getCurrentUserProfile(String email);

    UserProfileResponse updateCurrentUserProfile(String email, UpdateUserProfileRequest request);
}

