package com.renacer.renacer.users.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.renacer.renacer.users.models.UserModel;
import com.renacer.renacer.users.models.UserModelSafeData;
import com.renacer.renacer.users.services.UserService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@Controller
@RequestMapping("/api/users")
@AllArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/")
    public ResponseEntity<Iterable<UserModel>> getAllUsers() {
        Iterable<UserModel> users = userService.findAllUsers();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<UserModel> getUser(@PathVariable String username) {
        return new ResponseEntity<>(userService.findUserByUsername(username), HttpStatus.OK);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserModelSafeData> getEmail(@PathVariable String email) {
        return new ResponseEntity<>(userService.findUserByEmail(email), HttpStatus.OK);
    }

    /*
     * @PutMapping("/{id}")
     * public ResponseEntity<UserModel> putUser(@PathVariable UUID
     * id, @RequestHeader("Authorization") String authToken,
     * 
     * @RequestBody @Valid UserModel userModel) {
     * String token = authToken.replace("Bearer ", "");
     * 
     * UserModel userUpdated = userService.updateUser(userModel, id, token);
     * 
     * return new ResponseEntity<>(userUpdated, HttpStatus.OK);
     * 
     * }
     */

}
