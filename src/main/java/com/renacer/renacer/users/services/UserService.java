package com.renacer.renacer.users.services;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.users.models.UserModel;
import com.renacer.renacer.users.repository.UserRepository;
import com.renacer.renacer.util.JwtService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public Iterable<UserModel> findAllUsers() {
        return userRepository.findAll();
    }

    public UserModel findUserByUsername(String username) {
        Optional<UserModel> user = userRepository.findByUsername(username);
        return user.orElseThrow(() -> new NotFoundException("User", username));

    }

    public UserModel findUserById(UUID id) {
        Optional<UserModel> user = userRepository.findById(id);
        return user.orElseThrow(() -> new NotFoundException("User", id.toString()));
    }

    /*
     * public UserModelDTO updateUser(UserModelDTO userModelDTO, UUID id, String
     * token) {
     * Optional<UserModel> userModelFound = userRepository.findById(id);
     * if (userModelFound.isPresent()) {
     * UserModel userModel = userModelFound.get();
     * if ((validateUserRolAdmin(token) ||
     * validateUserIdentity(userModel.getUsername(), token)) &&
     * userModel.getProviders().contains("Local")) {
     * userModel.setUsername(userModelDTO.getUsername());
     * userModel.setEmail(userModelDTO.getEmail());
     * userModel.setPassword(passwordEncoder.encode(userModelDTO.getPassword()));
     * return convertToUserModelDTO( userRepository.save(userModel) );
     * } else {
     * throw new
     * AccessDeniedException("You are not authorized to update this user");
     * }
     * 
     * } else {
     * throw new NotFoundException("User", id.toString());
     * }
     * 
     * }
     */

    private Boolean validateUserIdentity(String username, String token) {
        return jwtService.getUsernameFromToken(token).equals(username);
    }

    private Boolean validateUserRolAdmin(String token) {
        return jwtService.getRolesFromToken(token).contains("ADMIN");
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserModel user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User", username));
        User userDetails = new User(user.getUsername(), user.getPassword(), user.getAuthorities());
        return userDetails;
    }

}
