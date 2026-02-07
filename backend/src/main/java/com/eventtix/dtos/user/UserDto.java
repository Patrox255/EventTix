package com.eventtix.dtos.user;

import lombok.Data;

@Data
public class UserDto {
    private Integer id;
    private String username;
    private String email;
    private String role;

}
