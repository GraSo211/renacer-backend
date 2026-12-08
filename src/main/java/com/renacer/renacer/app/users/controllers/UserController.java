package com.renacer.renacer.app.users.controllers;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.renacer.renacer.app.users.models.Role;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.app.users.models.UserModelSafeData;
import com.renacer.renacer.app.users.services.UserService;
import com.renacer.renacer.configuration.security.CurrentUser;

import lombok.AllArgsConstructor;

@Controller
@RequestMapping("/api/users")
@AllArgsConstructor
public class UserController {
    private final UserService userService;
    private final CurrentUser currentUser;

    @GetMapping("/")
    public ResponseEntity<Iterable<UserModel>> getAllUsers() {
        Iterable<UserModel> users = userService.findAllUsers();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @GetMapping("/paginated")
    public ResponseEntity<Iterable<UserModel>> getPaginatedUsers(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String role,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String q,
            @PageableDefault(sort = "created_at", direction = Sort.Direction.DESC) Pageable pageable) {
        return new ResponseEntity<>(userService.searchUsers(role, q, pageable), HttpStatus.OK);
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<UserModel> getUser(@PathVariable String username) {
        currentUser.checkSelfOrAdmin(username);
        return new ResponseEntity<>(userService.findUserByUsername(username), HttpStatus.OK);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserModelSafeData> getEmail(@PathVariable String email) {
        currentUser.checkSelfOrAdmin(email);
        return new ResponseEntity<>(userService.findUserByEmail(email), HttpStatus.OK);
    }

    @PutMapping("/{id}/role/{role}")
    public ResponseEntity<HttpStatus> putUserRol(@PathVariable String id, @PathVariable Role role) {

        userService.updateUserRole(id, role);

        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/{id}/active/{active}")
    public ResponseEntity<UserModel> putUserActive(@PathVariable java.util.UUID id, @PathVariable boolean active) {
        return new ResponseEntity<>(userService.updateUserActive(id, active, currentUser.get().getId()), HttpStatus.OK);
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
