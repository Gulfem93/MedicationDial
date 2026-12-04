package com.example.medicationdial.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.medicationdial.models.UserModel;

public interface UserRepository extends JpaRepository<UserModel, Long> {
    Optional<UserModel> findByUserEmail(String userEmail);

    boolean existsByUserEmail(String userEmail);

}
