package com.odap.util;

import com.odap.model.User;

/**
 * Thread-safe singleton for managing the current authenticated user session.
 * Replaces the unsafe static field in LoginController.
 */
public final class SessionManager {
    private static volatile SessionManager instance;
    private volatile User currentUser;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            synchronized (SessionManager.class) {
                if (instance == null) {
                    instance = new SessionManager();
                }
            }
        }
        return instance;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void clear() {
        this.currentUser = null;
    }

    public int getCurrentUserId() {
        return currentUser != null ? currentUser.getId() : 0;
    }

    public String getCurrentUserRole() {
        return currentUser != null ? currentUser.getRole() : "";
    }
}
