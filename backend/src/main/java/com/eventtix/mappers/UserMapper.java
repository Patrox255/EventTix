package com.eventtix.mappers;

import com.eventtix.dtos.user.RegisterUserRequest;
import com.eventtix.dtos.user.UserDto;
import com.eventtix.entities.user.AuthUserDetails;
import com.eventtix.entities.user.User;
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
