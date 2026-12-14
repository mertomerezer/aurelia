package service;

import auth.PermissionPolicy;
import model.Operation;
import model.Role;
import model.User;
import persistence.PasswordHasher;
import persistence.UserFileStore;
import structures.UserLinkedList;
import structures.UserNode;

import java.io.IOException;

public class AuthService {
    private final UserLinkedList users;
    private final UserFileStore userFileStore;
    private final UserFileStore.LoadReport loadReport;
    private User currentUser;

    public AuthService(UserLinkedList users, UserFileStore userFileStore)
            throws IOException {
        if (users == null || userFileStore == null) {
            throw new IllegalArgumentException(
                    "Kullanıcı listesi ve dosya servisi gerekli."
            );
        }

        this.users = users;
        this.userFileStore = userFileStore;
        this.loadReport = userFileStore.loadInto(users);
    }

    public UserFileStore.LoadReport getLoadReport() {
        return loadReport;
    }

    public boolean createFirstAdmin(User user) throws IOException {
        if (user == null
                || !users.isEmpty()
                || !loadReport.getErrors().isEmpty()
                || user.getUserId() <= 0
                || isBlank(user.getUsername())
                || isBlank(user.getDisplayName())
                || isBlank(user.getPassword())
                || user.getRole() != Role.ADMIN) {
            return false;
        }

        User admin = new User(
                user.getUserId(),
                user.getUsername().trim(),
                user.getDisplayName().trim(),
                PasswordHasher.hash(user.getPassword()),
                Role.ADMIN
        );

        if (!users.addUser(admin)) {
            return false;
        }

        try {
            userFileStore.save(users);
            return true;
        } catch (IOException e) {
            users.removeByUserId(admin.getUserId());
            throw e;
        }
    }

    public boolean addUser(User user) throws IOException {
        if (!isAllowed(Operation.USER_MANAGEMENT)) {
            return false;
        }

        if (user == null
                || user.getUserId() <= 0
                || isBlank(user.getUsername())
                || isBlank(user.getDisplayName())
                || isBlank(user.getPassword())
                || user.getRole() == null) {
            return false;
        }

        User storedUser = new User(
                user.getUserId(),
                user.getUsername().trim(),
                user.getDisplayName().trim(),
                PasswordHasher.hash(user.getPassword()),
                user.getRole()
        );

        if (!users.addUser(storedUser)) {
            return false;
        }

        try {
            userFileStore.save(users);
            return true;
        } catch (IOException e) {
            users.removeByUserId(storedUser.getUserId());
            throw e;
        }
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

        if (!PasswordHasher.verify(password, user.getPassword())) {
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

    public boolean updateUserRole(int userId, Role newRole)
            throws IOException {
        if (!isAllowed(Operation.USER_MANAGEMENT)
                || userId <= 0
                || newRole == null) {
            return false;
        }

        User user = users.findByUserId(userId);
        if (user == null) {
            return false;
        }

        Role oldRole = user.getRole();
        user.setRole(newRole);

        try {
            userFileStore.save(users);
            return true;
        } catch (IOException e) {
            user.setRole(oldRole);
            throw e;
        }
    }

    public boolean updateUser(int userId, String username, String displayName,
                              String newPassword, Role role) throws IOException {
        if (!isAllowed(Operation.USER_MANAGEMENT)
                || userId <= 0
                || isBlank(username)
                || isBlank(displayName)
                || role == null) {
            return false;
        }

        User user = users.findByUserId(userId);
        if (user == null) return false;

        User usernameOwner = users.findByUsername(username.trim());
        if (usernameOwner != null && usernameOwner.getUserId() != userId) return false;

        String previousUsername = user.getUsername();
        String previousDisplayName = user.getDisplayName();
        String previousPassword = user.getPassword();
        Role previousRole = user.getRole();
        user.setUsername(username.trim());
        user.setDisplayName(displayName.trim());
        user.setRole(role);
        if (!isBlank(newPassword)) user.setPassword(PasswordHasher.hash(newPassword));

        try {
            userFileStore.save(users);
            return true;
        } catch (IOException exception) {
            user.setUsername(previousUsername);
            user.setDisplayName(previousDisplayName);
            user.setPassword(previousPassword);
            user.setRole(previousRole);
            throw exception;
        }
    }

    public boolean deleteUser(int userId) throws IOException {
        if (!isAllowed(Operation.USER_MANAGEMENT) || userId <= 0) {
            return false;
        }

        User user = users.findByUserId(userId);
        if (user == null || !users.removeByUserId(userId)) {
            return false;
        }

        try {
            userFileStore.save(users);
        } catch (IOException e) {
            users.addUser(user);
            throw e;
        }

        if (currentUser != null && currentUser.getUserId() == userId) {
            logout();
        }

        return true;
    }

    public boolean isAllowed(Operation operation) {
        return PermissionPolicy.isAllowed(currentUser, operation);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
    public UserSummary[] listUsers() {
        if (!isAllowed(Operation.USER_MANAGEMENT)) {
            throw new SecurityException("Kullanıcı listesini görüntüleme yetkiniz yok.");
        }

        UserSummary[] result = new UserSummary[users.size()];
        UserNode current = users.getHead();
        int index = 0;

        while (current != null) {
            User user = current.getUser();

            result[index] = new UserSummary(
                    user.getUserId(),
                    user.getUsername(),
                    user.getDisplayName(),
                    user.getRole()
            );

            index++;
            current = current.getNext();
        }

        return result;
    }
}
