package com.erp.placement_portal.security;

import com.erp.placement_portal.entity.AppUser;
import com.erp.placement_portal.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {

    private final AppUserRepository appUserRepository;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);
        String email = oidcUser.getEmail();

        if (email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException(
                new OAuth2Error("invalid_user", "Google account did not provide an email address.", null),
                "Google account did not provide an email address."
            );
        }

        AppUser appUser = appUserRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new OAuth2AuthenticationException(
                new OAuth2Error("unauthorized_user", "Account is not registered in the placement portal.", null),
                "Account is not registered in the placement portal."
            ));

        String role = appUser.getRole().startsWith("ROLE_")
            ? appUser.getRole()
            : "ROLE_" + appUser.getRole();

        return new DefaultOidcUser(
            List.of(new SimpleGrantedAuthority(role)),
            oidcUser.getIdToken(),
            oidcUser.getUserInfo(),
            "email"
        );
    }
}
