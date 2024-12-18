package com.renacer.renacer.users.services;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Service;

import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.users.models.UserModel;
import com.renacer.renacer.users.models.UserModelDTO;
import com.renacer.renacer.users.repository.UserRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public Iterable<UserModelDTO> findAllUsers() {
        Iterable<UserModelDTO> usersModelDTO = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .map(this::convertToUserModelDTO).collect(Collectors.toList());
        return usersModelDTO;
    }

    public UserModelDTO findUserByUsername(String username) {
        Optional<UserModel> user = userRepository.findByUsername(username);
        return user.map(this::convertToUserModelDTO).orElseThrow(() -> new NotFoundException("User", username));

    }

    public UserModelDTO findUserById(UUID id) {
        Optional<UserModel> user = userRepository.findById(id);
        return user.map(this::convertToUserModelDTO).orElseThrow(() -> new NotFoundException("User", id.toString()));
    }

    public UserModelDTO updateUser(UserModelDTO userModelDTO, UUID id) {
        Optional<UserModel> userModelFound = userRepository.findById(id);
        if (userModelFound.isPresent()) {
            UserModel userModel = userModelFound.get();
            userModel.setUsername(userModelDTO.getUsername());
            userModel.setEmail(userModelDTO.getEmail());
            userModel.setPassword(userModelDTO.getPassword());
            return convertToUserModelDTO(userModel);
        } else {
            return null;
        }
    }



    public UserModelDTO signUp(UserModelDTO userModelDTO) {
        return convertToUserModelDTO(userRepository.save(convertToUserModel(userModelDTO)));
    }



    public UserModel convertToUserModel(UserModelDTO userModelDTO) {
        UserModel userModel = new UserModel();
        userModel.setUsername(userModelDTO.getUsername());
        userModel.setEmail(userModelDTO.getEmail());
        userModel.setPassword(userModelDTO.getPassword());
        return userModel;
    }

    public UserModelDTO convertToUserModelDTO(UserModel userModel) {
        UserModelDTO userModelDTO = new UserModelDTO();
        userModelDTO.setUsername(userModel.getUsername());
        userModelDTO.setEmail(userModel.getEmail());
        userModelDTO.setPassword(userModel.getPassword());
        return userModelDTO;

    }

}
