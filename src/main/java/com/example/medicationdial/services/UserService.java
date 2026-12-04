package com.example.medicationdial.services;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.medicationdial.data.UsersData;
import com.example.medicationdial.enums.UserRole;
import com.example.medicationdial.models.UserModel;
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

    // Spring Security girişte bu metodu çağırır: e-postayla kullanıcıyı bulur,
    // şifreyi BCrypt ile kendisi karşılaştırır.
    @Override
    public UserDetails loadUserByUsername(String userEmail) throws UsernameNotFoundException {
        String email = userEmail == null ? "" : userEmail.trim().toLowerCase();
        UserModel user = userRepository.findByUserEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı: " + email));

        UserRole role = user.getUserRole() != null ? user.getUserRole() : UserRole.USER;
        return User.withUsername(user.getUserEmail())
                // DB'deki değer zaten BCrypt hash'i: tekrar encode ETME, olduğu gibi ver
                .password(user.getPassword())
                .roles(role.name())
                .build();
    }

    @Transactional
    public UserModel register(UsersData userdata) {
        if (userRepository.existsByUserEmail(userdata.getUserEmail())) {
            throw new IllegalArgumentException("Bu e-posta zaten kayıtlı");
        }
        UserRole role = userdata.getUserRole() != null && userdata.getUserRole().isSignupRole()
                ? userdata.getUserRole()
                : UserRole.USER;

        UserModel user = new UserModel();
        user.setUserEmail(userdata.getUserEmail().trim().toLowerCase());
        user.setUserName(userdata.getUserName());
        user.setUserSurname(userdata.getUserSurname());
        user.setUserRole(role);
        user.setPassword(passwordEncoder.encode(userdata.getUserPassword()));

        return userRepository.save(user);
    }

}
