package com.example.medicationdial.data;

import com.example.medicationdial.enums.UserRole;

import lombok.Data;

@Data
public class UsersData {
    private String userName;
    private String userSurname;
    private String userEmail;
    private String userPassword;
    private UserRole userRole;
}
