package com.renacer.renacer.auth.controllers;



import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;


import com.renacer.renacer.auth.models.AuthModel;
import com.renacer.renacer.auth.models.AuthResponse;
import com.renacer.renacer.users.models.UserModel;
import com.renacer.renacer.users.models.UserModelSignUpDTO;
import com.renacer.renacer.users.services.UserDetailServiceImpl;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@Controller
@AllArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final UserDetailServiceImpl userDetailServiceImpl;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid AuthModel authModel) {
        return new ResponseEntity<>(this.userDetailServiceImpl.loginUser(authModel), HttpStatus.OK);

    }

    @PostMapping("/signup")
    public ResponseEntity<UserModel> postUser(@RequestBody @Valid UserModelSignUpDTO userModelSignUpDTO) {
        return new ResponseEntity<>(this.userDetailServiceImpl.signUp(userModelSignUpDTO), HttpStatus.CREATED);
    }

}
