package vigil.model;

import vigil.exception.InvalidInputException;
import vigil.storage.FileHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Owner: member 1. Course with assigned teacher and enrolled students stored in data/courses.txt. */
public class Course implements FileStorable, Searchable {

    private final String id;
    private final String name;
    private final String teacherId;
    private final List<String> studentIds;

    public Course(String id, String name, String teacherId, List<String> studentIds) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (teacherId == null || teacherId.isBlank()) {
            throw new IllegalArgumentException("teacherId must not be blank");
        }
        this.id = id;
        this.name = name;
        this.teacherId = teacherId;
        this.studentIds = studentIds == null
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(studentIds));
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public List<String> getStudentIds() {
        return studentIds;
    }

    public static Course fromFileLine(String line) throws InvalidInputException {
        if (line == null || line.isBlank()) {
            throw new InvalidInputException("Course record line is empty");
        }
        String[] fields = FileHandler.split(line);
        if (fields.length != 4) {
            throw new InvalidInputException("Expected 4 fields in course record, got " + fields.length);
        }

        String id = fields[0];
        String name = fields[1];
        String teacherId = fields[2];
        String rawStudentIds = fields[3];

        if (isInvalidId(id)) {
            throw new InvalidInputException("Invalid course id: " + id);
        }
        if (name.isBlank()) {
            throw new InvalidInputException("Course name must not be blank");
        }
        if (isInvalidId(teacherId)) {
            throw new InvalidInputException("Invalid teacher id: " + teacherId);
        }

        List<String> studentIds = new ArrayList<>();
        if (!rawStudentIds.isBlank()) {
            for (String studentId : rawStudentIds.split(",", -1)) {
                if (isInvalidId(studentId)) {
                    throw new InvalidInputException("Invalid student id in course: " + studentId);
                }
                studentIds.add(studentId);
            }
        }

        return new Course(id, name, teacherId, studentIds);
    }

    private static boolean isInvalidId(String id) {
        return id == null || id.isBlank() || id.contains(",") || id.contains(";") || id.contains(":");
    }

    @Override
    public String toFileLine() {
        return FileHandler.join(id, name, teacherId, String.join(",", studentIds));
    }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return false;
        }
        String query = keyword.toLowerCase();
        return id.toLowerCase().contains(query)
                || name.toLowerCase().contains(query)
                || teacherId.toLowerCase().contains(query);
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}
