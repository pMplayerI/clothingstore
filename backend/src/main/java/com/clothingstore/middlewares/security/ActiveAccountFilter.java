package com.clothingstore.middlewares.security;

import com.clothingstore.models.user.User;
import com.clothingstore.repositories.persistence.user.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Ends a session as soon as its account is deactivated, deleted or given another role.
 * Without it the rights stored in the session at login would last until the session expires.
 */
class ActiveAccountFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    ActiveAccountFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && !(authentication instanceof AnonymousAuthenticationToken) && !stillValid(authentication)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            SecurityContextHolder.clearContext();
        }
        chain.doFilter(request, response);
    }

    private boolean stillValid(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .filter(user -> "ACTIVE".equals(user.status()))
                .filter(user -> hasRoleOf(authentication, user))
                .isPresent();
    }

    private boolean hasRoleOf(Authentication authentication, User user) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + user.role().name()));
    }
}
