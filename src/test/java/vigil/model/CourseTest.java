package vigil.model;

import org.junit.jupiter.api.Test;
import vigil.exception.InvalidInputException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseTest {

    @Test
    void roundTripsCourseWithStudents() throws InvalidInputException {
        Course course = new Course("C-1", "OOP", "U-9", List.of("U-1", "U-2"));

        assertEquals("C-1|OOP|U-9|U-1,U-2", course.toFileLine());

        Course parsed = Course.fromFileLine(course.toFileLine());
        assertEquals("C-1", parsed.getId());
        assertEquals("OOP", parsed.getName());
        assertEquals("U-9", parsed.getTeacherId());
        assertEquals(List.of("U-1", "U-2"), parsed.getStudentIds());
    }

    @Test
    void roundTripsCourseWithNoStudents() throws InvalidInputException {
        Course course = new Course("C-2", "Data Structures", "U-9", List.of());

        assertEquals("C-2|Data Structures|U-9|", course.toFileLine());

        Course parsed = Course.fromFileLine(course.toFileLine());
        assertTrue(parsed.getStudentIds().isEmpty());
    }

    @Test
    void defensivelyCopiesStudentIds() {
        List<String> input = new ArrayList<>(List.of("U-1"));
        Course course = new Course("C-1", "OOP", "U-9", input);

        input.add("U-2");
        assertEquals(List.of("U-1"), course.getStudentIds());
        assertThrows(UnsupportedOperationException.class, () -> course.getStudentIds().add("U-3"));
    }

    @Test
    void matchesKeywordCaseInsensitively() {
        Course course = new Course("C-1", "Object Oriented Programming", "U-9", List.of("U-1"));

        assertTrue(course.matches("c-1"));
        assertTrue(course.matches("oriented"));
        assertTrue(course.matches("u-9"));
        assertFalse(course.matches("algorithms"));
        assertFalse(course.matches(null));
    }

    @Test
    void rejectsMalformedCourseLines() {
        assertThrows(InvalidInputException.class, () -> Course.fromFileLine(""));
        assertThrows(InvalidInputException.class, () -> Course.fromFileLine("C-1|OOP|U-9"));
        assertThrows(InvalidInputException.class, () -> Course.fromFileLine("C,1|OOP|U-9|U-1"));
        assertThrows(InvalidInputException.class, () -> Course.fromFileLine("C-1|OOP|U-9|U:1"));
    }
}
