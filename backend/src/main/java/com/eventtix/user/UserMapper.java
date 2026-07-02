package com.eventtix.user;

import com.eventtix.user.dtos.RegisterUserRequest;
import com.eventtix.user.dtos.UserDto;
import com.eventtix.user.auth.AuthUserDetails;
import com.eventtix.user.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    public User toEntity(RegisterUserRequest registerUserRequest);
    @Mapping(target="role", source="role.name")
    public AuthUserDetails toAuthUserDetails(User user);
    @Mapping(target="role", source = "role.name")
    public UserDto toUserDto(User user);
}
