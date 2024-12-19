package com.renacer.renacer.auth.services;

import org.springframework.stereotype.Service;

import com.renacer.renacer.users.models.UserModel;
import com.renacer.renacer.users.models.UserModelDTO;
import com.renacer.renacer.users.models.UserModelSignUpDTO;
import com.renacer.renacer.users.repository.UserRepository;
import com.renacer.renacer.users.services.UserService;
import com.renacer.renacer.util.JwtService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final UserService userService;
    private final JwtService jwtService;

    public Boolean logIn(String username, String password) {
        UserModelDTO userModelDTO = userService.findUserByUsername(username);
        
        return true;

    }

    public String signUp(UserModelSignUpDTO userModelSignUpDTO) {
        UserModel userCreated = userRepository.save(convertToUserModel(userModelSignUpDTO)) ;
        String token = jwtService.getToken(userCreated);
        return token;
    }




    public UserModel convertToUserModel(UserModelSignUpDTO userModelSignUpDTO) {
        UserModel userModel = new UserModel();
        userModel.setUsername(userModelSignUpDTO.getUsername());
        userModel.setEmail(userModelSignUpDTO.getEmail());
        userModel.setPassword(userModelSignUpDTO.getPassword());
        userModel.setRole(userModelSignUpDTO.getRole());
        System.out.print(userModel);
        return userModel;
    }

    public UserModelSignUpDTO convertToUserModelSignUpDTO(UserModel userModel) {
        UserModelSignUpDTO userModelSignUpDTO = new UserModelSignUpDTO();
        userModelSignUpDTO.setUsername(userModel.getUsername());
        userModelSignUpDTO.setEmail(userModel.getEmail());
        userModelSignUpDTO.setPassword(userModel.getPassword());
        userModelSignUpDTO.setRole(userModel.getRole());
        return userModelSignUpDTO;

    }


}
