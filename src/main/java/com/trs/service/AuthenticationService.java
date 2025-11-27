package com.trs.service;

import com.trs.dao.UserDAO;
import com.trs.model.User;
import com.trs.util.SessionManager;

public class AuthenticationService {
    private UserDAO userDAO;

    public AuthenticationService() {
        this.userDAO = new UserDAO();
    }

    public boolean register(String name, String email, String phone, String password, String role) {
        // Basic validation
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            return false;
        }
        // In a real app, hash the password here
        User user = new User(name, email, phone, password, role);
        return userDAO.registerUser(user);
    }

    public User login(String email, String password) {
        User user = userDAO.loginUser(email, password);
        if (user != null) {
            SessionManager.getInstance().setCurrentUser(user);
        }
        return user;
    }

    public void logout() {
        SessionManager.getInstance().clearSession();
    }
}
