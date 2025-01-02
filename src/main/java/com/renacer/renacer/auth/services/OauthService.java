package com.renacer.renacer.auth.services;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.renacer.renacer.users.models.Role;
import com.renacer.renacer.users.models.UserModel;
import com.renacer.renacer.users.models.UserModelSignUpOauthDTO;
import com.renacer.renacer.users.models.UserProviderModel;
import com.renacer.renacer.users.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OauthService {

    private final UserRepository userRepository;

    public Object saveUser(UserModelSignUpOauthDTO userModelSignUpOauthDTO) {

        UserModel userModel = convertToUserModel(userModelSignUpOauthDTO);
        userModel.setRole(Role.USER);
        UserProviderModel userProviderModel = new UserProviderModel();
        userProviderModel.setUser_id(userModel);


        userModel.getProviders().add(userProviderModel);

        UserModel userCreated = userRepository.save(userModel);
        return userCreated;

    }



    public UserModel findUserByEmail(String email) {
        Optional<UserModel> userModel = userRepository.findByEmail(email);
        if (userModel.isEmpty()) {
            return null;
        } else {
            return userModel.get();
        }

    }

    public UserModel convertToUserModel(UserModelSignUpOauthDTO userModelSignUpOauthDTO) {
        UserModel userModel = new UserModel();
        userModel.setUsername(userModelSignUpOauthDTO.getUsername());
        userModel.setEmail(userModelSignUpOauthDTO.getEmail());
        userModel.setProviders(userModelSignUpOauthDTO.getProviders());
        return userModel;
    }

    public UserModelSignUpOauthDTO convertToUserModelSignUpOauthDTO(UserModel userModel) {
        UserModelSignUpOauthDTO userModelSignUpOauthDTO = new UserModelSignUpOauthDTO();
        userModelSignUpOauthDTO.setUsername(userModel.getUsername());
        userModelSignUpOauthDTO.setEmail(userModel.getEmail());
        userModelSignUpOauthDTO.setProviders(userModel.getProviders());
        return userModelSignUpOauthDTO;
    }

}
