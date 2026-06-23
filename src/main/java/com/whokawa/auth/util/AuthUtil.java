package com.whokawa.auth.util;

import com.whokawa.auth.security.CustomUserDetails;
import com.whokawa.common.exception.BusinessException;
import com.whokawa.common.exception.ErrorCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class AuthUtil {

    private AuthUtil() {
    }

    public static CustomUserDetails currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails details)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return details;
    }

    public static Long currentUserId() {
        return currentUser().getUserId();
    }

    public static java.util.Optional<Long> currentUserIdOptional() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails details)) {
            return java.util.Optional.empty();
        }
        return java.util.Optional.of(details.getUserId());
    }
}
