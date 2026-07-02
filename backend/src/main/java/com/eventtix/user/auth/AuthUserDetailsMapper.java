package com.eventtix.user.auth;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuthUserDetailsMapper {
    @Mapping(target = "id", source = "userId")
    AuthUserDetails toAuthUserDetails(JwtToken jwtToken);
}
