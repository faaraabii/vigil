package vigil.model;

import vigil.exception.InvalidInputException;
import vigil.storage.FileHandler;

/** Owner: member 1. Base class for all accounts stored in data/users.txt. */
public abstract class User implements FileStorable {

    private final String id;
    private final String name;
    private final String email;
    private final String passwordHash;

    protected User(String id, String name, String email, String passwordHash) {
        this.id = requireField("id", id);
        this.name = requireField("name", name);
        this.email = requireField("email", email);
        this.passwordHash = requireField("passwordHash", passwordHash);
    }

    private static String requireField(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public abstract String getDashboard();

    public static User fromFileLine(String line) throws InvalidInputException {
        if (line == null || line.isBlank()) {
            throw new InvalidInputException("User record line is empty");
        }
        String[] fields = FileHandler.split(line);
        if (fields.length != 5) {
            throw new InvalidInputException("Expected 5 fields in user record, got " + fields.length);
        }

        String id = fields[0];
        String role = fields[1];
        String name = fields[2];
        String email = fields[3];
        String passwordHash = fields[4];

        if (id.isBlank() || id.contains(",") || id.contains(";") || id.contains(":")) {
            throw new InvalidInputException("Invalid user id: " + id);
        }
        if (name.isBlank()) {
            throw new InvalidInputException("User name must not be blank");
        }
        if (email.isBlank()) {
            throw new InvalidInputException("User email must not be blank");
        }
        if (passwordHash.isBlank()) {
            throw new InvalidInputException("User password hash must not be blank");
        }

        return switch (role) {
            case "ADMIN" -> new Admin(id, name, email, passwordHash);
            case "TEACHER" -> new Teacher(id, name, email, passwordHash);
            case "STUDENT" -> new Student(id, name, email, passwordHash);
            default -> throw new InvalidInputException("Unknown user role: " + role);
        };
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + email + ")";
    }
}
