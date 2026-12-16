package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.UpdateUserRoleRequest;
import com.example.Smart_NutriFit.dto.response.AdminUserResponse;

import java.util.List;

public interface AdminUserService {

    List<AdminUserResponse> listerUtilisateurs();

    AdminUserResponse modifierRole(Long id, UpdateUserRoleRequest request, String adminEmail);

    void desactiverUtilisateur(Long id, String adminEmail);
}
