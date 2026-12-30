
package com.jobportal.service;

import com.jobportal.dao.UserDAO;
import com.jobportal.model.User;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public boolean registerUser(User user) {

        // Check empty fields
        if (user.getFullName() == null ||
                user.getFullName().isBlank() ||
                user.getEmail() == null ||
                user.getEmail().isBlank() ||
                user.getPassword() == null ||
                user.getRole() == null) {

            System.out.println("All fields are required!");
            return false;
        }

        // Check valid email
        if (!user.getEmail().matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            System.out.println("Invalid email address!");
            return false;
        }

        // Check password length
        if (user.getPassword().length() < 8) {
            System.out.println(
                    "Password must be at least 8 characters!");
            return false;
        }

        // Check valid role
        if (!user.getRole().equals("STUDENT") &&
                !user.getRole().equals("RECRUITER") &&
                !user.getRole().equals("ADMIN")) {

            System.out.println("Invalid user role!");
            return false;
        }

        return userDAO.registerUser(user);
    }
}

