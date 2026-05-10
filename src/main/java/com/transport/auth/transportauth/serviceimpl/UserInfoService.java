package com.transport.auth.transportauth.serviceimpl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.transport.auth.transportauth.dto.UserInfoDetails;
import com.transport.auth.transportauth.repository.UserInfoRepository;
import com.transport.auth.transportauth.user.UserInfo;

@Service
public class UserInfoService implements UserDetailsService {

    private final UserInfoRepository repository;
    private final PasswordEncoder encoder;

    @Autowired
    public UserInfoService(UserInfoRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Optional<UserInfo> userInfo = repository.findByEmail(username);

        return userInfo
                .map(UserInfoDetails::new)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found with email: " + username)
                );
    }

    public String addUser(UserInfo userInfo) {

        userInfo.setPassword(encoder.encode(userInfo.getPassword()));

        if (userInfo.getRoles() == null || userInfo.getRoles().isEmpty()) {
            userInfo.setRoles(List.of("ROLE_USER"));
        }

        repository.save(userInfo);

        return "User added successfully!";
    }
}