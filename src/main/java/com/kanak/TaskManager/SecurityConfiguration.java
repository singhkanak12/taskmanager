package com.kanak.TaskManager;

import com.kanak.TaskManager.filters.JwtRequestFilter;
import com.kanak.TaskManager.services.oauth2.OAuth2FailureHandler;
import com.kanak.TaskManager.services.oauth2.OAuth2SuccessHandler;
import com.kanak.TaskManager.services.oauth2.OAuth2UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@EnableWebSecurity
public class SecurityConfiguration extends WebSecurityConfigurerAdapter {

    // Configuring Authentication
    private final UserDetailsService authUserDetailsService;
    private final JwtRequestFilter jwtRequestFilter;
    
    // OAuth2 dependencies - optional, only injected if OAuth2 is configured
    private OAuth2UserService oAuth2UserService;
    private OAuth2FailureHandler oAuth2FailureHandler;
    private OAuth2SuccessHandler oAuth2SuccessHandler;

    public SecurityConfiguration(UserDetailsService authUserDetailsService, JwtRequestFilter jwtRequestFilter) {
        this.authUserDetailsService = authUserDetailsService;
        this.jwtRequestFilter = jwtRequestFilter;
    }

    // Optional OAuth2 dependencies - only injected if OAuth2 is configured
    @Autowired(required = false)
    public void setOAuth2UserService(OAuth2UserService oAuth2UserService) {
        this.oAuth2UserService = oAuth2UserService;
    }

    @Autowired(required = false)
    public void setOAuth2FailureHandler(OAuth2FailureHandler oAuth2FailureHandler) {
        this.oAuth2FailureHandler = oAuth2FailureHandler;
    }

    @Autowired(required = false)
    public void setOAuth2SuccessHandler(OAuth2SuccessHandler oAuth2SuccessHandler) {
        this.oAuth2SuccessHandler = oAuth2SuccessHandler;
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(authUserDetailsService);
    }

    @Bean
    public PasswordEncoder getPasswordEncoder(){
        return NoOpPasswordEncoder.getInstance();
    }

    // Configuring Authorisation

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .csrf()
                    .disable()
                .exceptionHandling()
                    .authenticationEntryPoint(new AuthEntryPoint())
                    .and()
                .sessionManagement()
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)  // telling spring security to not create a session
                    .and()
                .authorizeRequests()
                    .antMatchers("/admin/**").hasRole("ADMIN")
                    .antMatchers("/users/**").hasAnyRole("USER", "ADMIN")
                    .antMatchers(HttpMethod.GET, "/todos").hasRole("ADMIN")  // Only ADMIN can GET all tasks
                    .antMatchers(HttpMethod.POST, "/todos").authenticated()  // Any authenticated user can create tasks
                    .antMatchers("/register").permitAll()  // Allow registration without authentication
                    .antMatchers("/authenticate").permitAll()
                    .antMatchers("/oauth2/**", "/login/oauth2/**").permitAll()  // Allow OAuth2 endpoints
                    .antMatchers("/") .permitAll()
                    .anyRequest()
                        .authenticated();
        
        // Conditionally enable OAuth2 login only if OAuth2 is configured (when properties are uncommented)
        if (oAuth2UserService != null && oAuth2SuccessHandler != null && oAuth2FailureHandler != null) {
            http.oauth2Login()
                    .userInfoEndpoint()
                    .userService(oAuth2UserService)
                    .and()
                .successHandler(oAuth2SuccessHandler)
                .failureHandler(oAuth2FailureHandler);
        }
        
        http.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);   // telling spring security to make sure that our jwtreqfilter is called before the username and pwd auth filter is called
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }
}
