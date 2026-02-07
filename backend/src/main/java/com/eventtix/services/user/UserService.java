package com.eventtix.services.user;

import com.eventtix.dtos.user.RegisterUserRequest;
import com.eventtix.dtos.user.UserDto;
import com.eventtix.entities.user.User;
import com.eventtix.exceptions.user.PasswordsNotMatchException;
import com.eventtix.exceptions.user.UserAlreadyExistsException;
import com.eventtix.mappers.UserMapper;
import com.eventtix.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public User registerUser(RegisterUserRequest registerUserRequest) {
        if (!registerUserRequest.getPassword().equals(registerUserRequest.getConfirmPassword())) {
            throw new PasswordsNotMatchException();
        }

        if (userRepository.findByEmailOrName(registerUserRequest.getEmail(), registerUserRequest.getName())) {
            throw new UserAlreadyExistsException();
        }

        User user = userMapper.toEntity(registerUserRequest);
        user.setPassword(passwordEncoder.encode(registerUserRequest.getPassword()));

        userRepository.save(user);
        return user;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = userRepository.findUserByName(username).orElseThrow(()-> new UsernameNotFoundException("User not found with username: " + username));
        return userMapper.toAuthUserDetails(user);
    }
}
