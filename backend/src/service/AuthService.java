package service;

import model.User;
import structures.UserLinkedList;

public class AuthService {
    private final UserLinkedList users;
    private User currentUser;

    public AuthService(UserLinkedList users) {
        if (users == null) {
            throw new IllegalArgumentException("Kullanıcı listesi null olamaz.");
        }

        this.users = users;
    }

    public boolean addUser(User user) {
        if (user == null
                || isBlank(user.getUsername())
                || isBlank(user.getDisplayName())
                || isBlank(user.getPassword())
                || user.getRole() == null) {
            return false;
        }

        user.setUsername(user.getUsername().trim());
        user.setDisplayName(user.getDisplayName().trim());

        return users.addUser(user);
    }

    public AuthResult login(String username, String password) {
        currentUser = null;

        if (isBlank(username) || isBlank(password)) {
            return AuthResult.EMPTY_CREDENTIALS;
        }

        User user = users.findByUsername(username.trim());

        if (user == null) {
            return AuthResult.USER_NOT_FOUND;
        }

        if (!password.equals(user.getPassword())) {
            return AuthResult.WRONG_PASSWORD;
        }

        currentUser = user;
        return AuthResult.SUCCESS;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public String getCurrentUserDisplayName() {
        return currentUser == null ? null : currentUser.getDisplayName();
    }

    public String getCurrentUserRoleName() {
        return currentUser == null || currentUser.getRole() == null
                ? null
                : currentUser.getRole().name();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}