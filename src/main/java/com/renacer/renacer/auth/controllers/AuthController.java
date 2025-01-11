package com.renacer.renacer.auth.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.fasterxml.jackson.databind.ObjectMapper;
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
        String token = authService.logIn(auth.getUsername(), auth.getPassword());
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, String> response = new HashMap<>();

        try {
            if (token != null) {
                response.put("token", token);
                return new ResponseEntity<>(objectMapper.writeValueAsString(response), HttpStatus.OK);
            } else {
                response.put("error", "Incorrect Credentials.");
                return new ResponseEntity<>(objectMapper.writeValueAsString(response), HttpStatus.UNAUTHORIZED);
            }
        } catch (Exception e) {
            response.put("error", "Internal Server Error.");
            return new ResponseEntity<>("Error: " + e, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<String> postUser(@RequestBody @Valid UserModelSignUpDTO userModelSignUpDTO) {
        return new ResponseEntity<>(authService.signUp(userModelSignUpDTO), HttpStatus.CREATED);
    }

}
