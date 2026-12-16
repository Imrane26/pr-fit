package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.UpdateUserProfileRequest;
import com.example.Smart_NutriFit.dto.response.UserProfileResponse;
import com.example.Smart_NutriFit.entity.User;
import com.example.Smart_NutriFit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile(String email) {
        User user = findUserByEmail(email);
        return mapToProfileResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateCurrentUserProfile(String email, UpdateUserProfileRequest request) {
        User user = findUserByEmail(email);

        if (request.firstName() != null) {
            user.setFirstName(request.firstName().trim());
        }
        if (request.lastName() != null) {
            user.setLastName(request.lastName().trim());
        }
        if (request.age() != null) {
            user.setAge(request.age());
        }
        if (request.taille() != null) {
            user.setTaille(request.taille());
        }
        if (request.poids() != null) {
            user.setPoids(request.poids());
        }
        if (request.objectif() != null) {
            user.setObjectif(request.objectif());
        }

        User updatedUser = userRepository.save(user);
        return mapToProfileResponse(updatedUser);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé avec l'email : " + email));
    }

    private UserProfileResponse mapToProfileResponse(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().name())
                .age(user.getAge())
                .taille(user.getTaille())
                .poids(user.getPoids())
                .objectif(user.getObjectif())
                .createdAt(user.getCreatedAt())
                .build();
    }
}

