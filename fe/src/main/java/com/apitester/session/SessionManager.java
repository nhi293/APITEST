package com.apitester.session;

import com.apitester.dto.AuthResponse;

public class SessionManager {
    private static SessionManager instance;

    private String token;
    private Long userId;
    private String username;
    private String email;
    private String role;
    private String avatarUrl;

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void setSession(AuthResponse authResponse) {
        this.token = authResponse.getToken();
        this.userId = authResponse.getUserId();
        this.username = authResponse.getUsername();
        this.email = authResponse.getEmail();
        this.role = authResponse.getRole();
        this.avatarUrl = authResponse.getAvatarUrl();
    }

    public void clearSession() {
        this.token = null;
        this.userId = null;
        this.username = null;
        this.email = null;
        this.role = null;
        this.avatarUrl = null;
    }

    public boolean isLoggedIn() {
        return token != null && !token.isEmpty();
    }

    public String getToken() { return token; }
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getAvatarUrl() { return avatarUrl; }
}
