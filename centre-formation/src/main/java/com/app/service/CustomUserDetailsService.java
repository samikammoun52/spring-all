package com.app.service;

import com.app.model.entity.User;
import com.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
 
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("🔐 LOGIN ATTEMPT FOR: " + username);

        var userOpt = userRepository.findByEmail(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            System.out.println("✅ Found USER by email: " + user.getEmail());
            return createUserDetails(user.getEmail(), user.getMotDePasse(), "ROLE_" + user.getRole().name());
        }

        System.out.println("❌ USER NOT FOUND: " + username);
        throw new UsernameNotFoundException("Utilisateur non trouvé: " + username);
    }

    private UserDetails createUserDetails(String username, String password, String role) {
        return org.springframework.security.core.userdetails.User.builder()
            .username(username)
            .password(password)
            .authorities(role)
            .build();
    }
}