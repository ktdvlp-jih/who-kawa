package com.whokawa.admin.dto;

import com.whokawa.user.entity.UserRole;

public record AdminUserPatchRequest(
        UserRole role,
        String useYn,
        Boolean unlock
) {
}
