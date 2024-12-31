package com.renacer.renacer.auth.services;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.renacer.renacer.users.models.UserModel;
import com.renacer.renacer.users.models.UserModelOauth;
import com.renacer.renacer.users.models.UserModelSignUpOauthDTO;
import com.renacer.renacer.users.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OauthService {

    private final UserRepository userRepository;

    public Object saveUser(UserModelSignUpOauthDTO userModelSignUpOauthDTO) {
        UserModelOauth userModel = convertToUserModel(userModelSignUpOauthDTO);
        UserModelOauth userCreated = userRepository.save(UserModelOauth);
        return userCreated;

    }

    public UserModelSignUpOauthDTO findUserByUserName(String username){
        Optional<UserModel> userModel = userRepository.findByUsername(username);
        if(userModel.isEmpty()){
            return null;
        }else{
            UserModelSignUpOauthDTO userModelSignUpOauthDTO = convertToUserModelSignUpOauthDTO(userModel.get());
            return userModelSignUpOauthDTO ;
        }
        
    }

    public UserModelOauth convertToUserModel(UserModelSignUpOauthDTO userModelSignUpOauthDTO) {
        UserModelOauth userModel = new UserModelOauth();
        userModel.setUsername(userModelSignUpOauthDTO.getUsername());
        userModel.setEmail(userModelSignUpOauthDTO.getEmail());
        userModel.setProvider(userModelSignUpOauthDTO.getProvider());
        userModel.setProvider_id(userModelSignUpOauthDTO.getProvider_id());

        return userModel;
    }

    public UserModelSignUpOauthDTO convertToUserModelSignUpOauthDTO(UserModel userModel) {
        UserModelSignUpOauthDTO userModelSignUpOauthDTO = new UserModelSignUpOauthDTO();
        userModelSignUpOauthDTO.setUsername(userModel.getUsername());
        userModelSignUpOauthDTO.setEmail(userModel.getEmail());
        userModelSignUpOauthDTO.setProvider(userModel.getProvider());
        userModelSignUpOauthDTO.setProvider_id(userModel.getProvider_id());
        return userModelSignUpOauthDTO;
    }

}
