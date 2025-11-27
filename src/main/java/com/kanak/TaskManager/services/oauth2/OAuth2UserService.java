package com.kanak.TaskManager.services.oauth2;

import com.kanak.TaskManager.models.AuthProvider;
import com.kanak.TaskManager.models.AuthUserDetails;
import com.kanak.TaskManager.models.AppUser;
import com.kanak.TaskManager.models.auth.oauth2.OAuth2UserInfo;
import com.kanak.TaskManager.models.auth.oauth2.OAuth2UserInfoFactory;
import com.kanak.TaskManager.repositories.UserRepository;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.security.core.AuthenticationException;
import java.util.Optional;

@Service
@ConditionalOnProperty(name = "spring.security.oauth2.client.registration.google.client-id")
public class OAuth2UserService extends DefaultOAuth2UserService {
    private final UserRepository userRepository;

    public OAuth2UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public OAuth2User loadUser(OAuth2UserRequest oAuth2UserRequest) throws OAuth2AuthenticationException{
        OAuth2User oAuth2User = super.loadUser(oAuth2UserRequest);

        try{
            return processOAuth2User(oAuth2UserRequest, oAuth2User);
        }catch(AuthenticationException e){
            throw e;
        }catch(Exception e){
            // Throwing an instance of AuthenticationException will trigger the OAuth2AuthenticationFailureHandler
            throw new InternalAuthenticationServiceException(e.getMessage(), e.getCause());
        }
    }

    private OAuth2User processOAuth2User(OAuth2UserRequest oAuth2UserRequest, OAuth2User oAuth2User){
        OAuth2UserInfo oAuth2UserInfo = OAuth2UserInfoFactory.getOauth2UserInfo(oAuth2UserRequest.getClientRegistration().getRegistrationId(), oAuth2User.getAttributes());

        if(StringUtils.isEmpty(oAuth2UserInfo.getEmail())) {
            throw new OAuth2AuthenticationProcessingException("Email not found from OAuth2 provider");
        }

        Optional<AppUser> userOptional = userRepository.findByEmail(oAuth2UserInfo.getEmail());
        AppUser appUser;
        if(userOptional.isPresent()) {
            // We know this email

            appUser = userOptional.get();

            // Check if the same guy has signed up with some other Provider previously
            if(!appUser.getProvider().equals(AuthProvider.valueOf(oAuth2UserRequest.getClientRegistration().getRegistrationId()))) {
                throw new OAuth2AuthenticationProcessingException("Looks like you're signed up with " +
                        appUser.getProvider() + " account. Please use your " + appUser.getProvider() +
                        " account to login.");
            }

            // If not, that means he signed up with his email before, so update his account with oAuth info
            appUser = updateExistingUser(appUser, oAuth2UserInfo);
        } else {
            // Email not found in the database, he is a new user
            appUser = registerNewUser(oAuth2UserRequest, oAuth2UserInfo);
        }

        return AuthUserDetails.create(appUser, oAuth2User.getAttributes());
    }

    private AppUser registerNewUser(OAuth2UserRequest oAuth2UserRequest, OAuth2UserInfo oAuth2UserInfo) {
        AppUser appUser = new AppUser();

        appUser.setProvider(AuthProvider.valueOf(oAuth2UserRequest.getClientRegistration().getRegistrationId()));
        appUser.setProviderId(oAuth2UserInfo.getId());
        appUser.setName(oAuth2UserInfo.getName());
        appUser.setEmail(oAuth2UserInfo.getEmail());  // Changed from setUsername to setEmail
        appUser.setImageURL(oAuth2UserInfo.getImageUrl());
        
        // Automatically assign ADMIN role if email ends with @admin.in or @admin.com
        String email = oAuth2UserInfo.getEmail().toLowerCase();
        if (email.endsWith("@admin.in") || email.endsWith("@admin.com")) {
            appUser.setRole("ROLE_ADMIN");
        } else {
            appUser.setRole("ROLE_USER");
        }
        
        appUser.setActive(true);

        return userRepository.save(appUser);
    }

    private AppUser updateExistingUser(AppUser existingUser, OAuth2UserInfo oAuth2UserInfo) {
        existingUser.setName(oAuth2UserInfo.getName());
        existingUser.setImageURL(oAuth2UserInfo.getImageUrl());
        return userRepository.save(existingUser);
    }

}

class OAuth2AuthenticationProcessingException extends AuthenticationException {
    public OAuth2AuthenticationProcessingException(String msg, Throwable t) {
        super(msg, t);
    }

    public OAuth2AuthenticationProcessingException(String msg) {
        super(msg);
    }
}