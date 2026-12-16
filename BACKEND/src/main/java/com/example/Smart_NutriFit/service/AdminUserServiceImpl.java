package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.UpdateUserRoleRequest;
import com.example.Smart_NutriFit.dto.response.AdminUserResponse;
import com.example.Smart_NutriFit.entity.User;
import com.example.Smart_NutriFit.exception.ResourceNotFoundException;
import com.example.Smart_NutriFit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AdminUserResponse> listerUtilisateurs() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public AdminUserResponse modifierRole(Long id, UpdateUserRoleRequest request, String adminEmail) {
        User utilisateur = trouverUtilisateurOuLeverException(id);

        if (utilisateur.getEmail().equalsIgnoreCase(adminEmail)) {
            throw new IllegalArgumentException("Vous ne pouvez pas modifier votre propre rôle administrateur.");
        }

        utilisateur.setRole(request.role());
        return mapToResponse(userRepository.save(utilisateur));
    }

    @Override
    @Transactional
    public void desactiverUtilisateur(Long id, String adminEmail) {
        User utilisateur = trouverUtilisateurOuLeverException(id);

        if (utilisateur.getEmail().equalsIgnoreCase(adminEmail)) {
            throw new IllegalArgumentException("Vous ne pouvez pas désactiver votre propre compte administrateur.");
        }

        utilisateur.setEnabled(false);
        userRepository.save(utilisateur);
    }

    private User trouverUtilisateurOuLeverException(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'id : " + id));
    }

    private AdminUserResponse mapToResponse(User user) {
        return new AdminUserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole(),
                user.isEnabled(),
                user.getCreatedAt()
        );
    }
}
