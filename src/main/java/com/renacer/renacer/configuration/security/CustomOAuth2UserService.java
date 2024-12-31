package com.renacer.renacer.configuration.security;

import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import com.renacer.renacer.auth.services.OauthService;
import com.renacer.renacer.users.models.UserModelSignUpOauthDTO;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CustomOAuth2UserService  implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {
    private final OauthService oauthService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = new DefaultOAuth2UserService().loadUser(userRequest);
        ClientRegistration infoClient = userRequest.getClientRegistration();

        String name = oauth2User.getAttribute("name") ;

        UserModelSignUpOauthDTO userRegistered = oauthService.findUserByUserName(name);

        if (userRegistered == null) {
            String email = oauth2User.getAttribute("email");
            String provider = infoClient.getClientName();
            String provider_id = oauth2User.getAttribute("id");

            UserModelSignUpOauthDTO userModelSignUpOauthDTO = new UserModelSignUpOauthDTO();
            userModelSignUpOauthDTO.setUsername(name);
            userModelSignUpOauthDTO.setEmail(email);
            userModelSignUpOauthDTO.setProvider(provider);
            userModelSignUpOauthDTO.setProvider_id(provider_id);

            oauthService.saveUser(userModelSignUpOauthDTO);
        }
        return oauth2User;

    }
}