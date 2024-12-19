package com.renacer.renacer.auth.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.renacer.renacer.auth.models.AuthModel;
import com.renacer.renacer.auth.services.AuthService;
import com.renacer.renacer.users.models.UserModelSignUpDTO;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@Controller
@AllArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody AuthModel auth) {
        Boolean login = authService.logIn(auth.getUsername(), auth.getPassword());
        if (login) {
            return new ResponseEntity<>("", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("", HttpStatus.UNAUTHORIZED);
        }

    }

    @PostMapping("/signup")
    public ResponseEntity<String> postUser(@RequestBody @Valid UserModelSignUpDTO userModelSignUpDTO) {
        return new ResponseEntity<>(authService.signUp(userModelSignUpDTO), HttpStatus.CREATED);
    }

}
