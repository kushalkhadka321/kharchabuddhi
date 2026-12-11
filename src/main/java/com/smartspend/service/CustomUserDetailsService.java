package com.smartspend.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.smartspend.model.User;
import com.smartspend.repository.UserRepository;

// Spring Security calls this class to find a user during login
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String cleanName = username.trim().toLowerCase();

        User user = userRepository.findByUsername(cleanName)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Build Spring Security's own user object (full name needed because our class is also called User)
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .roles("USER")
                .build();
    }
}