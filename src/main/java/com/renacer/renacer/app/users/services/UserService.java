package com.renacer.renacer.app.users.services;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.renacer.renacer.app.users.models.Role;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.app.users.models.UserModelSafeData;
import com.renacer.renacer.app.users.repository.UserRepository;
import com.renacer.renacer.error.exceptions.BadRequestException;
import com.renacer.renacer.error.exceptions.NotFoundException;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public Iterable<UserModel> findAllUsers() {
        return userRepository.findAll();
    }

    public Iterable<UserModel> findAllPaginatedUsers(Pageable pageable) {
        return userRepository.findAllUsersPaginated(pageable);
    }

    public Iterable<UserModel> searchUsers(String role, String q, Pageable pageable) {
        String normalizedRole = "ADMIN".equalsIgnoreCase(role) ? "ADMIN" : "USER".equalsIgnoreCase(role) ? "USER" : "";
        String normalizedQuery = q == null ? "" : q.trim().toLowerCase();
        return userRepository.searchUsers(normalizedRole, normalizedQuery, pageable);
    }

    /**
     * Activa o desactiva una cuenta. Un administrador no puede desactivarse a sí
     * mismo ni dejar al sistema sin administradores activos.
     */
    public UserModel updateUserActive(UUID id, boolean active, UUID currentUserId) {
        UserModel user = findUserById(id);
        if (!active) {
            if (user.getId().equals(currentUserId)) {
                throw new BadRequestException("No podés desactivar tu propia cuenta.");
            }
            if (user.getRole() == Role.ADMIN && user.isActive()
                    && userRepository.countActiveAdmins() <= 1) {
                throw new BadRequestException("Tiene que quedar al menos un administrador activo.");
            }
        }
        user.setActive(active);
        return userRepository.save(user);
    }

    public UserModel findUserByUsername(String username) {
        Optional<UserModel> user = userRepository.findByUsername(username);
        return user.orElseThrow(() -> new NotFoundException("User", username));

    }

    public UserModelSafeData findUserByEmail(String email) {
        Optional<UserModel> userModel = userRepository.findByEmail(email);
        if (userModel.isEmpty())
            throw new NotFoundException("Email", email);
        UserModelSafeData user = new UserModelSafeData();
        user.setId(userModel.get().getId());
        user.setEmail(userModel.get().getEmail());
        user.setUsername(userModel.get().getUsername());
        user.setRole(userModel.get().getRole());
        return user;

    }

    public UserModel findUserById(UUID id) {
        Optional<UserModel> user = userRepository.findById(id);
        return user.orElseThrow(() -> new NotFoundException("User", id.toString()));
    }

    public void updateUserRole(String id, Role role) {
        Optional<UserModel> userModel = userRepository.findById(UUID.fromString(id));
        if (userModel.isEmpty())
            throw new NotFoundException("User", id);
        UserModel user = userModel.get();

        user.setRole(role);
        userRepository.save(user);
    }

    /*
     * public UserModelDTO updateUser(UserModelDTO userModelDTO, UUID id, String
     * token) {
     * Optional<UserModel> userModelFound = userRepository.findById(id);
     * if (userModelFound.isPresent()) {
     * UserModel userModel = userModelFound.get();
     * if ((validateUserRolAdmin(token) ||
     * validateUserIdentity(userModel.getUsername(), token)) &&
     * userModel.getProviders().contains("Local")) {
     * userModel.setUsername(userModelDTO.getUsername());
     * userModel.setEmail(userModelDTO.getEmail());
     * userModel.setPassword(passwordEncoder.encode(userModelDTO.getPassword()));
     * return convertToUserModelDTO( userRepository.save(userModel) );
     * } else {
     * throw new
     * AccessDeniedException("You are not authorized to update this user");
     * }
     * 
     * } else {
     * throw new NotFoundException("User", id.toString());
     * }
     * 
     * }
     */

}
