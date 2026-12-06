package persistence;

import model.Role;
import model.User;
import structures.UserLinkedList;
import structures.UserNode;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.Base64;

public class UserFileStore {
    private final Path file;

    public UserFileStore(Path file) {
        if (file == null) {
            throw new IllegalArgumentException("Dosya yolu gerekli.");
        }
        this.file = file;
    }

    public void loadInto(UserLinkedList users) throws IOException {
        if (users == null) {
            throw new IllegalArgumentException("Kullanıcı listesi gerekli.");
        }

        if (!Files.exists(file)) {
            return;
        }

        try (BufferedReader reader =
                     Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;

            while ((line = reader.readLine()) != null) {
                try {
                    String[] fields = line.split("\\t", -1);
                    if (fields.length != 5) {
                        continue;
                    }

                    int userId = Integer.parseInt(fields[0]);
                    String username = decode(fields[1]);
                    String displayName = decode(fields[2]);
                    Role role = Role.valueOf(fields[3]);
                    String passwordHash = decode(fields[4]);

                    User user = new User(
                            userId, username, displayName, passwordHash, role
                    );

                    users.addUser(user);
                } catch (IllegalArgumentException e) {
                    // Hatalı veya geçersiz kayıt atlanır.
                }
            }
        }
    }

    public void save(UserLinkedList users) throws IOException {
        if (users == null) {
            throw new IllegalArgumentException("Kullanıcı listesi gerekli.");
        }

        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path tempFile = file.resolveSibling(file.getFileName() + ".tmp");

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
            Files.move(tempFile, file,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tempFile, file, StandardCopyOption.REPLACE_EXISTING);
        }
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
}