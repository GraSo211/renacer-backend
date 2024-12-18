package com.renacer.renacer.users.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.renacer.renacer.users.models.UserModelDTO;
import com.renacer.renacer.users.services.UserService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@Controller
@RequestMapping("/api/users")
@AllArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/")
    public ResponseEntity<Iterable<UserModelDTO>> getAllUsers() {
        Iterable<UserModelDTO> users = userService.findAllUsers();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @GetMapping("/{username}")
    public ResponseEntity<UserModelDTO> getUser(@PathVariable String username) {
        return new ResponseEntity<>(userService.findUserByUsername(username), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserModelDTO> putUser(@PathVariable UUID id, @RequestBody @Valid UserModelDTO userModelDTO) {
        return new ResponseEntity<>(userService.updateUser(userModelDTO, id), HttpStatus.OK);

    }

    @PostMapping("/signup")
    public ResponseEntity<UserModelDTO> postUser(@RequestBody @Valid UserModelDTO userModelDTO) {
        return new ResponseEntity<>(userService.signUp(userModelDTO), HttpStatus.CREATED);
    }



}
