package vigil.model;

import vigil.storage.FileHandler;

/** Owner: member 1. Student account. */
public class Student extends User implements Searchable {

    public Student(String id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash);
    }

    @Override
    public String getDashboard() {
        return "Student";
    }

    @Override
    public String toFileLine() {
        return FileHandler.join(getId(), "STUDENT", getName(), getEmail(), getPasswordHash());
    }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return false;
        }
        String query = keyword.toLowerCase();
        return getId().toLowerCase().contains(query)
                || getName().toLowerCase().contains(query)
                || getEmail().toLowerCase().contains(query);
    }
}
