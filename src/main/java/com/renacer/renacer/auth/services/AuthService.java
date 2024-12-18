package com.renacer.renacer.auth.services;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.renacer.renacer.users.models.UserModelDTO;
import com.renacer.renacer.users.services.UserService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthService {
    
    private final UserService userService;

    public Boolean logIn(String username, String password) {
        UserModelDTO userModelDTO = userService.findUserByUsername(username);
        String hashPassword = hashPassword(password);
        return userModelDTO.getPassword().equals(hashPassword);

    }


        public String hashPassword(String password) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(16);
        String finalPassword = encoder.encode(password);
        return finalPassword;

    }
}
