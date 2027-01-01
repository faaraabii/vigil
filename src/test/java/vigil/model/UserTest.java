package vigil.model;

import org.junit.jupiter.api.Test;
import vigil.exception.InvalidInputException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserTest {

    @Test
    void roundTripsAdminTeacherAndStudentThroughFileLine() throws InvalidInputException {
        User admin = new Admin("U-1", "Tariq", "tariq@example.com", "salt1:hash1");
        User teacher = new Teacher("U-2", "Nadia", "nadia@example.com", "salt2:hash2");
        User student = new Student("U-3", "Ayesha", "ayesha@example.com", "salt3:hash3");

        User parsedAdmin = User.fromFileLine(admin.toFileLine());
        User parsedTeacher = User.fromFileLine(teacher.toFileLine());
        User parsedStudent = User.fromFileLine(student.toFileLine());

        assertInstanceOf(Admin.class, parsedAdmin);
        assertEquals("Admin", parsedAdmin.getDashboard());
        assertEquals("U-1", parsedAdmin.getId());
        assertEquals("Tariq", parsedAdmin.getName());
        assertEquals("tariq@example.com", parsedAdmin.getEmail());
        assertEquals("salt1:hash1", parsedAdmin.getPasswordHash());

        assertInstanceOf(Teacher.class, parsedTeacher);
        assertEquals("Teacher", parsedTeacher.getDashboard());
        assertEquals("U-2", parsedTeacher.getId());

        assertInstanceOf(Student.class, parsedStudent);
        assertEquals("Student", parsedStudent.getDashboard());
        assertEquals("U-3", parsedStudent.getId());
    }

    @Test
    void parsesEscapedPipeInNameSafely() throws InvalidInputException {
        Student student = new Student("U-4", "A|B", "ab@example.com", "salt:hash");
        User parsed = User.fromFileLine(student.toFileLine());

        assertEquals("A|B", parsed.getName());
    }

    @Test
    void studentMatchesKeywordCaseInsensitively() {
        Student student = new Student("U-10", "Ayesha Rahman", "ayesha@du.ac.bd", "salt:hash");

        assertTrue(student.matches("ayesha"));
        assertTrue(student.matches("u-10"));
        assertTrue(student.matches("DU.AC.BD"));
        assertFalse(student.matches("unknown"));
        assertFalse(student.matches(" "));
        assertFalse(student.matches(null));
    }

    @Test
    void rejectsMalformedOrUnknownUserLines() {
        assertThrows(InvalidInputException.class, () -> User.fromFileLine(""));
        assertThrows(InvalidInputException.class, () -> User.fromFileLine("U-1|STUDENT|OnlyThree"));
        assertThrows(InvalidInputException.class, () -> User.fromFileLine("U-1|GUEST|Name|a@b.com|s:h"));
        assertThrows(InvalidInputException.class, () -> User.fromFileLine("U:1|STUDENT|Name|a@b.com|s:h"));
    }

    @Test
    void rejectsBlankFieldsInConstructor() {
        assertThrows(IllegalArgumentException.class, () -> new Student(" ", "A", "a@b.com", "s:h"));
        assertThrows(IllegalArgumentException.class, () -> new Teacher("U-1", "", "a@b.com", "s:h"));
        assertThrows(IllegalArgumentException.class, () -> new Admin("U-1", "A", null, "s:h"));
    }
}
