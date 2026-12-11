package persistence;

import model.Role;
import model.User;
import structures.UserLinkedList;
import structures.UserNode;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;

public class UserFileStore {
    private final Path file;

    public UserFileStore(Path file) {
        if (file == null) {
            throw new IllegalArgumentException("Dosya yolu gerekli.");
        }
        this.file = file;
    }

    public LoadReport loadInto(UserLinkedList users) throws IOException {
        if (users == null) {
            throw new IllegalArgumentException("Kullanıcı listesi gerekli.");
        }

        LoadReport report = new LoadReport();

        if (!Files.exists(file)) {
            return report;
        }

        boolean migrationNeeded = false;
        int lineNumber = 0;

        try (BufferedReader reader =
                     Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    if (countFields(line) != 5) {
                        throw new IllegalArgumentException("Alan sayısı hatalı.");
                    }

                    int userId = Integer.parseInt(getField(line, 0));
                    String username = decode(getField(line, 1));
                    String displayName = decode(getField(line, 2));
                    Role role = Role.valueOf(getField(line, 3));
                    String storedPassword = decode(getField(line, 4));

                    String passwordHash;
                    if (storedPassword.startsWith("pbkdf2$")) {
                        passwordHash = storedPassword;
                    } else {
                        passwordHash = PasswordHasher.hash(storedPassword);
                        migrationNeeded = true;
                        report.migrated++;
                    }

                    User user = new User(
                            userId,
                            username,
                            displayName,
                            passwordHash,
                            role
                    );

                    if (!users.addUser(user)) {
                        throw new IllegalArgumentException(
                                "Geçersiz veya yinelenen kullanıcı ID'si/kullanıcı adı."
                        );
                    }

                    report.loaded++;
                } catch (RuntimeException e) {
                    report.addError(lineNumber, e.getMessage());
                }
            }
        }

        if (migrationNeeded && !report.hasErrors()) {
            save(users);
        }

        return report;
    }

    public void save(UserLinkedList users) throws IOException {
        if (users == null) {
            throw new IllegalArgumentException("Kullanıcı listesi gerekli.");
        }

        Path absoluteFile = file.toAbsolutePath();
        Path parent = absoluteFile.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path tempFile = absoluteFile.resolveSibling(
                absoluteFile.getFileName().toString() + ".tmp"
        );

        try (BufferedWriter writer =
                     Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
            UserNode current = users.getHead();

            while (current != null) {
                User user = current.getUser();

                writer.write(user.getUserId()
                        + "\t" + encode(user.getUsername())
                        + "\t" + encode(user.getDisplayName())
                        + "\t" + user.getRole().name()
                        + "\t" + encode(user.getPassword()));
                writer.newLine();

                current = current.getNext();
            }
        }

        try {
            Files.move(
                    tempFile,
                    absoluteFile,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(
                    tempFile,
                    absoluteFile,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }

    private int countFields(String line) {
        int count = 1;

        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == '\t') {
                count++;
            }
        }

        return count;
    }

    private String getField(String line, int fieldNumber) {
        int start = 0;

        for (int i = 0; i < fieldNumber; i++) {
            int separator = line.indexOf('\t', start);

            if (separator < 0) {
                throw new IllegalArgumentException("Eksik alan.");
            }

            start = separator + 1;
        }

        int end = line.indexOf('\t', start);

        if (end < 0) {
            end = line.length();
        }

        return line.substring(start, end);
    }

    private String encode(String value) {
        return Base64.getEncoder().encodeToString(
                value.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String decode(String value) {
        return new String(
                Base64.getDecoder().decode(value),
                StandardCharsets.UTF_8
        );
    }

    public static class LoadReport {
        private int loaded;
        private int migrated;
        private String errors = "";

        private void addError(int line, String message) {
            errors += "Satır " + line + ": "
                    + (message == null ? "Geçersiz kayıt." : message)
                    + System.lineSeparator();
        }

        private boolean hasErrors() {
            return !errors.isEmpty();
        }

        public int getLoadedCount() {
            return loaded;
        }

        public int getMigratedCount() {
            return migrated;
        }

        public String getErrors() {
            return errors;
        }
    }
}