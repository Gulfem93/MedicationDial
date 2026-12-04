package com.example.medicationdial.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.medicationdial.models.UserModels;

public interface UserRepository extends JpaRepository<UserModels, Long> {
    Optional<UserModels> findByUserEmail(String userEmail);

    boolean existsByUserEmail(String userEmail);

}
