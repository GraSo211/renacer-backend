package com.renacer.renacer.auth.services;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.users.models.UserModel;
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
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    public String logIn(String username, String password) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        UserDetails user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User", username));
        String token = jwtService.getToken(user);
        return token;

    }

    public String signUp(UserModelSignUpDTO userModelSignUpDTO) {
        userModelSignUpDTO.setPassword(passwordEncoder.encode(userModelSignUpDTO.getPassword()));
        UserModel userCreated = userRepository.save(convertToUserModel(userModelSignUpDTO));
        String token = jwtService.getToken(userCreated);
        return token;

    }

    public UserModel convertToUserModel(UserModelSignUpDTO userModelSignUpDTO) {
        UserModel userModel = new UserModel();
        userModel.setUsername(userModelSignUpDTO.getUsername());
        userModel.setEmail(userModelSignUpDTO.getEmail());
        userModel.setPassword( userModelSignUpDTO.getPassword());
        userModel.setRole(userModelSignUpDTO.getRole());
        return userModel;
    }

    public UserModelSignUpDTO convertToUserModelSignUpDTO(UserModel userModel) {
        UserModelSignUpDTO userModelSignUpDTO = new UserModelSignUpDTO();
        userModelSignUpDTO.setUsername(userModel.getUsername());
        userModelSignUpDTO.setEmail(userModel.getEmail());
        userModelSignUpDTO.setPassword(userModel.getPassword() );
        userModelSignUpDTO.setRole(userModel.getRole());
        return userModelSignUpDTO;
    }

}
