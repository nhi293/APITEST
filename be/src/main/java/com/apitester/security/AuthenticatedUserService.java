package com.apitester.security;

import com.apitester.entity.User;
import com.apitester.exception.UnauthorizedException;
import com.apitester.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/**
 * Resolves the authenticated user from the JWT/SecurityContext.
 * All controllers should use this instead of trusting client-provided X-User-Id.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticatedUserService {

    private final UserRepository userRepository;

    /**
     * Returns the currently authenticated user's database ID.
     * @throws UnauthorizedException if no authenticated user is found
     */
    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("No authenticated user found");
        }

        String username;
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            username = userDetails.getUsername();
        } else if (principal instanceof String s) {
            username = s;
        } else {
            throw new UnauthorizedException("Unable to extract user identity from token");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found in database: " + username));

        log.debug("Resolved authenticated userId: {} for username: {}", user.getId(), username);
        return user.getId();
    }

    /**
     * Returns the currently authenticated User entity.
     * @throws UnauthorizedException if no authenticated user is found
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("No authenticated user found");
        }

        String username;
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            username = userDetails.getUsername();
        } else if (principal instanceof String s) {
            username = s;
        } else {
            throw new UnauthorizedException("Unable to extract user identity from token");
        }

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found in database: " + username));
    }
}
