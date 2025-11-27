package com.kanak.TaskManager.models.auth.oauth2;

import com.kanak.TaskManager.models.AuthProvider;

import java.util.Map;

// To handle OAuth2 provider and return appropriate UserInfo object
public class OAuth2UserInfoFactory {
    public static OAuth2UserInfo getOauth2UserInfo(String regID, Map<String, Object> attributes){
        if(regID.equalsIgnoreCase(AuthProvider.google.toString())) {
            return new GoogleOAuth2UserInfo(attributes);
        }else{
            System.out.println("Returning NULL from oAuthUserInfoFactory - Unsupported provider: " + regID);
            return null;
        }
    }
}
