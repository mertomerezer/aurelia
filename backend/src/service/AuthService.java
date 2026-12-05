package service;

import model.User;
import structures.UserLinkedList;
import auth.PermissionPolicy;
import model.Operation;
import persistence.PasswordHasher;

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
                || user.getUserId() <= 0
                || isBlank(user.getUsername())
                || isBlank(user.getDisplayName())
                || isBlank(user.getPassword())
                || user.getRole() == null) {
            return false;
        }
        if (isAllowed(Operation.USER_MANAGEMENT)){
            return false;
        }

        String username = user.getUsername().trim();
        String displayName = user.getDisplayName().trim();
        String hashedPassword = PasswordHasher.hash(user.getPassword());

        User storedUser = new User(
                user.getUserId(),
                username,
                displayName,
                hashedPassword,
                user.getRole()
        );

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
        return currentUser == null || currentUser.getRole() == null ? null : currentUser.getRole().name();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public boolean isAllowed(Operation operation){
        return PermissionPolicy.isAllowed(currentUser, operation);
    }
}