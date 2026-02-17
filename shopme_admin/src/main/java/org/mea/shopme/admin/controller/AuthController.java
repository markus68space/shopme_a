package org.mea.shopme.admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;



@RestController
@RequestMapping("/")
public class AuthController {

    private final AuthenticationManager authenticationManager;

    public AuthController(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/loginRest")
    public ResponseEntity<?> login(@RequestBody LoginRequest request,
    		HttpServletRequest httpRequest
    		) {

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );
        
        // 1. Store authentication in the security context
        SecurityContextHolder.getContext().setAuthentication(auth);
        
        // 2. Create a session and attach the security context
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(
        		HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
        		SecurityContextHolder.getContext()
        );
        		

        return ResponseEntity.ok("Login successful");
    }
}
