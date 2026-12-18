package com.gentech.usermanagement.security;

import com.gentech.usermanagement.exception.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtil {

    public static String getLoggedInUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null ||
                !auth.isAuthenticated() ||
                auth.getPrincipal().equals("anonymousUser")) {

            throw new AccessDeniedException("The User not authenticated");
        }

        return auth.getName();
    }
}
