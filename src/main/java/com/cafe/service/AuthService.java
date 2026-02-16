package com.cafe.service;

import com.cafe.model.Role;
import com.cafe.model.User;

public class AuthService {
    private static User currentUser;
    
    public static void setCurrentUser(User user) {
        currentUser = user;
    }
    
    public static User getCurrentUser() {
        return currentUser;
    }
    
    public static boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == Role.ADMIN;
    }
    
    public static boolean isAuthenticated() {
        return currentUser != null;
    }
    
    public static void logout() {
        currentUser = null;
    }
}
