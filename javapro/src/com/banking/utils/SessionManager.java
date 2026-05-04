// src/com/banking/utils/SessionManager.java (continued)
package src.com.banking.utils;

import src.com.banking.models.User;

public class SessionManager {
    private static SessionManager instance;
    private User currentUser;
    private long loginTime;
    
    private SessionManager() {}
    
    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    public void setCurrentUser(User user) {
        this.currentUser = user;
        this.loginTime = System.currentTimeMillis();
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public void clearSession() {
        this.currentUser = null;
        this.loginTime = 0;
    }
    
    public boolean isSessionValid() {
        if (currentUser == null) return false;
        // Session expires after 30 minutes of inactivity
        long elapsed = System.currentTimeMillis() - loginTime;
        return elapsed < 30 * 60 * 1000;
    }
    
    public long getLoginTime() {
        return loginTime;
    }
}