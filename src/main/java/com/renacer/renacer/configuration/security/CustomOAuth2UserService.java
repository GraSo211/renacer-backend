package com.renacer.renacer.configuration.security;

import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import com.renacer.renacer.auth.services.OauthService;
import com.renacer.renacer.users.models.UserModel;
import com.renacer.renacer.users.models.UserModelSignUpOauthDTO;
import com.renacer.renacer.users.models.UserProviderModel;
import com.renacer.renacer.util.JwtService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {
    private final OauthService oauthService;
    

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // para obtener datos del usuario
        OAuth2User oauth2User = new DefaultOAuth2UserService().loadUser(userRequest);
        // para obtener datos del provider
        ClientRegistration infoClient = userRequest.getClientRegistration();

        // buscar usuario por email
        String email = oauth2User.getAttribute("email");
        UserModel userRegistered = oauthService.findUserByEmail(email);

        // crear userprovider
        UserProviderModel userProviderModel = new UserProviderModel();
        userProviderModel.setUser_id(userRegistered);
        userProviderModel.setProvider(infoClient.getClientName());
        String providerId;
        if (oauth2User.getAttribute("sub") != null) {
            // Proveedor: Google
            providerId = oauth2User.getAttribute("sub");
        } else if (oauth2User.getAttribute("id") != null) {
            // Proveedor: Facebook
            providerId = oauth2User.getAttribute("id");
        } else {
            throw new IllegalArgumentException("No se pudo obtener el ID del usuario OAuth2");
        }
        userProviderModel.setProvider_id(providerId);

        // si NO existe el usuario
        if (userRegistered == null) {
            // obtener nombre
            String name = oauth2User.getAttribute("name");

            // creamos el usuario
            UserModelSignUpOauthDTO userModelSignUpOauthDTO = new UserModelSignUpOauthDTO();
            userModelSignUpOauthDTO.setUsername(name);
            userModelSignUpOauthDTO.setEmail(email);
            userModelSignUpOauthDTO.getProviders().add(userProviderModel);
            UserModel newUser = oauthService.saveUser(userModelSignUpOauthDTO);
            userProviderModel.setUser_id(newUser);

            oauthService.saveUserProvider(userProviderModel);

            // si existe el usuario, buscamos si no tiene el provider actual registrado
        } else if (!userRegistered.getProviders().contains(userProviderModel)
                || userRegistered.getProviders().isEmpty()) {

            // lo agregamos
            userRegistered.getProviders().add(userProviderModel);
            oauthService.saveUserProvider(userProviderModel);

        }
        return oauth2User;

    }
}