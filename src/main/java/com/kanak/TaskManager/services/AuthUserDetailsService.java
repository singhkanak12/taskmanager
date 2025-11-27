package com.kanak.TaskManager.services;

import com.kanak.TaskManager.models.AuthUserDetails;
import com.kanak.TaskManager.models.AppUser;
import com.kanak.TaskManager.repositories.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthUserDetailsService implements UserDetailsService {

    final UserRepository userRepo;

    public AuthUserDetailsService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public AuthUserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Note: Spring Security interface uses "username" but we use email
        Optional<AppUser> appUser = userRepo.findByEmail(email);

        appUser.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return appUser.map(AuthUserDetails::new).get();
    }
}
