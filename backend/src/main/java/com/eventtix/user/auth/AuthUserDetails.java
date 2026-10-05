package com.eventtix.user.auth;

import com.eventtix.user.entities.RoleEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Setter
@Getter
@AllArgsConstructor
public class AuthUserDetails implements UserDetails {
    private String username;
    private String password;
    private RoleEnum role;
    private Integer id;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (role==null) {
            return List.of();
        }
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
}
