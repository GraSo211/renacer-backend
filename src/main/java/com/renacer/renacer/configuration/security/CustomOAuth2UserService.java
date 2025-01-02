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
        userProviderModel.setProvider_id(oauth2User.getAttribute("id"));

        // si NO existe el usuario
        if (userRegistered == null) {
            // obtener nombre
            String name = oauth2User.getAttribute("name");

            // creamos el usuario
            UserModelSignUpOauthDTO userModelSignUpOauthDTO = new UserModelSignUpOauthDTO();
            userModelSignUpOauthDTO.setUsername(name);
            userModelSignUpOauthDTO.setEmail(email);
            userModelSignUpOauthDTO.getProviders().add(userProviderModel);
            oauthService.saveUser(userModelSignUpOauthDTO);

            // si existe el usuario, buscamos si no tiene el provider actual registrado
        } else if (!userRegistered.getProviders().contains(userProviderModel)) {
            // lo agregamos
            userRegistered.getProviders().add(userProviderModel);
            oauthService.saveUser(oauthService.convertToUserModelSignUpOauthDTO(userRegistered));

        }
        return oauth2User;

    }
}