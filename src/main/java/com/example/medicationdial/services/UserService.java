package com.example.medicationdial.services;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.medicationdial.data.UsersData;
import com.example.medicationdial.enums.UserRole;
import com.example.medicationdial.models.UserModels;
import com.example.medicationdial.repository.UserRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String userEmail) throws UsernameNotFoundException {
        UserModels user = userRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı: " + userEmail));

        UserRole role = user.getUserRole() != null ? user.getUserRole() : UserRole.USER;
        return User.withUsername(user.getUserEmail())
                .password(user.getPassword())
                .roles(role.name())
                .build();
    }

    @Transactional
    public UserModels register(UsersData userdata) {
        if (userRepository.existsByUserEmail(userdata.getUserEmail())) {
            throw new IllegalArgumentException("Bu e-posta zaten kayıtlı");
        }
        UserRole role = userdata.getUserRole() != null && userdata.getUserRole().isSignupRole()
                ? userdata.getUserRole()
                : UserRole.USER;

        UserModels users = new UserModels();
        users.setUserEmail(userdata.getUserEmail());
        users.setUserName(userdata.getUserName());
        users.setUserRole(role);
        users.setUserSurname(userdata.getUserSurname());
        users.setPassword(passwordEncoder.encode(userdata.getUserPassword()));

        return userRepository.save(users);
    }

}
