package com.portal.prioritisation.api;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Returns the authenticated user's username and roles for the frontend UI. */
@RestController
@RequestMapping("/api")
public class AuthController {

    public record CurrentUser(String username, List<String> roles) {
    }

    @GetMapping("/me")
    public CurrentUser me(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.startsWith("ROLE_") ? a.substring(5) : a)
                .toList();
        return new CurrentUser(authentication.getName(), roles);
    }
}
