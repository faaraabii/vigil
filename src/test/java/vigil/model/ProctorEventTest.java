package vigil.model;

import org.junit.jupiter.api.Test;
import vigil.exception.InvalidInputException;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProctorEventTest {

    private final LocalDateTime time = LocalDateTime.of(2027, 1, 10, 10, 7, 31);
    private final List<ProctorEvent> events = List.of(
            new FocusLostEvent(time, "S-12", "E-1"),
            new FullscreenExitEvent(time, "S-12", "E-1"),
            new ClipboardEvent(time, "S-12", "E-1"));

    @Test
    void severitiesAddUp() {
        int total = 0;
        for (ProctorEvent e : events) {
            total += e.getSeverity();
        }
        assertEquals(6, total);
    }

    @Test
    void eachTypeSurvivesSavingAndReading() throws Exception {
        for (ProctorEvent e : events) {
            ProctorEvent back = ProctorEvent.fromFileLine(e.toFileLine(), "S-12", "E-1");
            assertEquals(e.getClass(), back.getClass());
            assertEquals(time, back.getTime());
            assertEquals("S-12", back.getStudentId());
            assertEquals("E-1", back.getExamId());
        }
    }

    @Test
    void brokenLinesAreRejected() {
        for (String bad : List.of("hello", "EVENT|DANCING|2027-01-10T10:07:31", "EVENT|CLIPBOARD|yesterday")) {
            assertThrows(InvalidInputException.class, () -> ProctorEvent.fromFileLine(bad, "S-12", "E-1"));
        }
    }
}
