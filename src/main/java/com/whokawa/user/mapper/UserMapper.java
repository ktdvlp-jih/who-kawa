package com.whokawa.user.mapper;

import com.whokawa.auth.dto.MeResponse;
import com.whokawa.user.entity.AppUser;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "id", target = "userId")
    MeResponse toMeResponse(AppUser user);
}
