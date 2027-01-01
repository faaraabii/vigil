package vigil.model;

import vigil.storage.FileHandler;

/** Owner: member 1. Administrator account. */
public class Admin extends User {

    public Admin(String id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash);
    }

    @Override
    public String getDashboard() {
        return "Admin";
    }

    @Override
    public String toFileLine() {
        return FileHandler.join(getId(), "ADMIN", getName(), getEmail(), getPasswordHash());
    }
}
