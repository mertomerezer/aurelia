package service;

import model.Role;

public class UserSummary {
    private final int userId;
    private final String username;
    private final String displayName;
    private final Role role;

    public UserSummary(int userId, String username, String displayName, Role role) {
        this.userId = userId;
        this.username = username;
        this.displayName = displayName;
        this.role = role;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Role getRole() {
        return role;
    }
}