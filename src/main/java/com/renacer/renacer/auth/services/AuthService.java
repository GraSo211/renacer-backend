package com.renacer.renacer.auth.services;

import java.util.Optional;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.renacer.renacer.configuration.security.JwtUtils;
import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.users.models.Role;
import com.renacer.renacer.users.models.UserModel;
import com.renacer.renacer.users.models.UserModelSignUpDTO;
import com.renacer.renacer.users.models.UserProviderModel;
import com.renacer.renacer.users.repository.UserRepository;


import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final JwtUtils jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    public String logIn(String username, String password) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        UserDetails user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User", username));
        //String token = jwtUtil.createToken(user);
        //return token;
        return "";
    }

    public String signUp(UserModelSignUpDTO userModelSignUpDTO) {
        userModelSignUpDTO.setPassword(passwordEncoder.encode(userModelSignUpDTO.getPassword()));
        UserModel user = convertToUserModel(userModelSignUpDTO);
        user.setRole(Role.USER);
        UserProviderModel userProvider = new UserProviderModel();
        userProvider.setUser_id(user);
        userProvider.setProvider("Local");

        user.getProviders().add(userProvider);

        Optional<UserModel> userFinded = userRepository.findByEmail(userModelSignUpDTO.getEmail());
        UserModel userCreated;
        if (!userFinded.isPresent()) {
            userCreated = userRepository.save(user);
        } else {
            userCreated = userFinded.get();
            userCreated.setPassword(userModelSignUpDTO.getPassword());

        }

        //String token = jwtService.getToken(userCreated);
        //return token;
        return "";

    }

    public UserModel convertToUserModel(UserModelSignUpDTO userModelSignUpDTO) {
        UserModel userModel = new UserModel();
        userModel.setUsername(userModelSignUpDTO.getUsername());
        userModel.setEmail(userModelSignUpDTO.getEmail());
        userModel.setPassword(userModelSignUpDTO.getPassword());
        return userModel;
    }

    public UserModelSignUpDTO convertToUserModelSignUpDTO(UserModel userModel) {
        UserModelSignUpDTO userModelSignUpDTO = new UserModelSignUpDTO();
        userModelSignUpDTO.setUsername(userModel.getUsername());
        userModelSignUpDTO.setEmail(userModel.getEmail());
        userModelSignUpDTO.setPassword(userModel.getPassword());
        return userModelSignUpDTO;
    }

}
