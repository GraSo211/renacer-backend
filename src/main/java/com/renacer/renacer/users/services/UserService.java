package com.renacer.renacer.users.services;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.users.models.UserModel;
import com.renacer.renacer.users.repository.UserRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserService{

    private final UserRepository userRepository;

    public Iterable<UserModel> findAllUsers() {
        return userRepository.findAll();
    }

    public UserModel findUserByUsername(String username) {
        Optional<UserModel> user = userRepository.findByUsername(username);
        return user.orElseThrow(() -> new NotFoundException("User", username));

    }

    public UserModel findUserById(UUID id) {
        Optional<UserModel> user = userRepository.findById(id);
        return user.orElseThrow(() -> new NotFoundException("User", id.toString()));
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
