package com.carbooking.service;

import com.carbooking.dao.UserDAO;
import com.carbooking.model.User;

import java.sql.SQLException;

/**
 * UserService - encapsulates registration and authentication business rules.
 */
public class UserService {

    private final UserDAO userDAO;

    public UserService() throws SQLException {
        this.userDAO = new UserDAO();
    }

    /**
     * Registers a new user after validation.
     * @return the generated user ID
     * @throws IllegalArgumentException if validation fails
     */
    public int register(String firstName, String lastName, String email,
                        String phone, String password, String licence)
            throws SQLException, IllegalArgumentException {

        if (firstName == null || firstName.isBlank())
            throw new IllegalArgumentException("First name is required.");
        if (email == null || !email.contains("@"))
            throw new IllegalArgumentException("Enter a valid email address.");
        if (password == null || password.length() < 6)
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        if (userDAO.emailExists(email))
            throw new IllegalArgumentException("An account with this email already exists.");

        User user = new User(0, firstName.trim(), lastName.trim(),
                             email.trim().toLowerCase(), phone, password, licence);
        return userDAO.register(user);
    }

    /**
     * Authenticates a user.
     * @return the User object if successful, null otherwise
     */
    public User login(String email, String password) throws SQLException {
        if (email == null || password == null) return null;
        return userDAO.login(email.trim().toLowerCase(), password);
    }

    public User findById(int id) throws SQLException {
        return userDAO.findById(id);
    }
}
