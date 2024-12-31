package com.renacer.renacer.configuration.security;

import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;

import com.renacer.renacer.auth.services.OauthService;
import com.renacer.renacer.users.models.Role;
import com.renacer.renacer.users.models.UserModel;
import com.renacer.renacer.users.models.UserModelSignUpOauthDTO;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class HandlerOidcUser extends OidcUserService {
    private final OauthService oauthService;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);
        ClientRegistration infoClient = userRequest.getClientRegistration();

        String name = oidcUser.getGivenName();

        Object user2 = oauthService.findUserByUserName(name);

        String email = oidcUser.getEmail();
        String provider = infoClient.getClientName();
        String provider_id = oidcUser.getSubject();

        UserModelSignUpOauthDTO userModelSignUpOauthDTO = new UserModelSignUpOauthDTO();
        userModelSignUpOauthDTO.setUsername(name);
        userModelSignUpOauthDTO.setEmail(email);
        userModelSignUpOauthDTO.setProvider(provider);
        userModelSignUpOauthDTO.setProvider_id(provider_id);

        if (user2 != null) {

            return super.loadUser(userRequest);
        } else {
            UserModel userModel = oauthService.convertToUserModel(userModelSignUpOauthDTO);
            userModel.setRole(Role.USER);
            
            oauthService.saveUser(oauthService.convertToUserModelSignUpOauthDTO(userModel));
            return super.loadUser(userRequest);
        }

    }

}