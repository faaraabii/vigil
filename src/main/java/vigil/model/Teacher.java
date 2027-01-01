package vigil.model;

import vigil.storage.FileHandler;

/** Owner: member 1. Teacher account. */
public class Teacher extends User {

    public Teacher(String id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash);
    }

    @Override
    public String getDashboard() {
        return "Teacher";
    }

    @Override
    public String toFileLine() {
        return FileHandler.join(getId(), "TEACHER", getName(), getEmail(), getPasswordHash());
    }
}
