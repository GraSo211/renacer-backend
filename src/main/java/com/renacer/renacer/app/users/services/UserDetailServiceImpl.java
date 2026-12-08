package com.renacer.renacer.app.users.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.renacer.renacer.app.users.models.Role;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.app.users.models.UserModelSignUpDTO;
import com.renacer.renacer.app.users.repository.UserRepository;
import com.renacer.renacer.auth.models.AuthModel;
import com.renacer.renacer.auth.models.AuthResponse;
import com.renacer.renacer.configuration.security.JwtUtils;
import com.renacer.renacer.error.exceptions.NotFoundException;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserDetailServiceImpl implements UserDetailsService {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtUtils jwtUtils;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        UserModel userModel = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User", email));

        List<SimpleGrantedAuthority> authorityList = new ArrayList<>();
        SimpleGrantedAuthority role = new SimpleGrantedAuthority("ROLE_".concat(userModel.getRole().toString()));
        authorityList.add(role);

        return new User(userModel.getUsername(), userModel.getPassword(), userModel.isActive(), true, true, true,
                authorityList);
    }

    public AuthResponse loginUser(AuthModel authModel) {
        String username = authModel.username();
        String password = authModel.password();

        Authentication authentication = this.authenticate(username, password);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String accessToken = jwtUtils.createToken(authentication);
  
        AuthResponse authResponse = new AuthResponse(username, "User loged successfuly.", accessToken, true);
        return authResponse;
    }

    public Authentication authenticate(String username, String password) {
        try {
            UserDetails userDetails = this.loadUserByUsername(username);
            if (!passwordEncoder.matches(password, userDetails.getPassword())) {
                throw new BadCredentialsException("Invalid Username or password");
            }
            // Se comprueba después de la contraseña, para no revelar qué cuentas existen.
            if (!userDetails.isEnabled()) {
                throw new org.springframework.security.access.AccessDeniedException("La cuenta está desactivada.");
            }

            return new UsernamePasswordAuthenticationToken(username, password, userDetails.getAuthorities());
        } catch (NotFoundException e) {
            throw new BadCredentialsException("Invalid Username or password");

        }

    }

    public AuthResponse signUp(UserModelSignUpDTO userModelSignUpDTO) {
        UserModel userModel = new UserModel();
        userModel.setEmail(userModelSignUpDTO.getEmail());
        userModel.setUsername(userModelSignUpDTO.getUsername());
        userModel.setPassword(passwordEncoder.encode(userModelSignUpDTO.getPassword()));
        userModel.setRole(Role.USER);

        UserModel userCreated = userRepository.save(userModel);

        Authentication authentication = new UsernamePasswordAuthenticationToken(userCreated.getUsername(), null,
                userCreated.getAuthorities());
        String accessToken = jwtUtils.createToken(authentication);
        AuthResponse authResponse = new AuthResponse(userCreated.getUsername(), "User registered Succesfuly.",
                accessToken, true);
        return authResponse;
    }

}
