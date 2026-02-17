package org.mea.shopme.admin.security;

import org.mea.shopme.core.user.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public AuthenticationService(UserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public boolean authenticate(String email, String rawPassword) {
        return repo.findByEmail(email)
                   .map(user -> encoder.matches(rawPassword, user.getPassword()))
                   .orElse(false);
    }

    
}

