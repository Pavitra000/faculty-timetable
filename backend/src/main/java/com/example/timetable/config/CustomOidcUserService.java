package com.example.timetable.config;

import com.example.timetable.entity.AppUser;
import com.example.timetable.repository.AppUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/** Maps a verified Google account to an application role stored in app_user. */
@Service
public class CustomOidcUserService extends OidcUserService {

    private final AppUserRepository appUserRepository;

    public CustomOidcUserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) {
        OidcUser googleUser = super.loadUser(userRequest);
        String email = googleUser.getEmail();
        Object emailVerified = googleUser.getAttribute("email_verified");

        if (email == null || email.isBlank() || !Boolean.TRUE.equals(emailVerified)) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("email_not_verified"),
                    "A verified Google e-mail address is required");
        }

        AppUser appUser = appUserRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new OAuth2AuthenticationException(
                        new OAuth2Error("not_registered"),
                        "E-mail is not registered in the system"));

        return new DefaultOidcUser(
                List.of(new SimpleGrantedAuthority("ROLE_" + appUser.getRole().toUpperCase(Locale.ROOT))),
                googleUser.getIdToken(), googleUser.getUserInfo());
    }
}
