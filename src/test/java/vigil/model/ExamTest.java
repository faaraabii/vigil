package vigil.model;

import org.junit.jupiter.api.Test;
import vigil.exception.InvalidInputException;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ExamTest {

    private static final String LINE =
        "E-7|C-2|Final|2027-03-05T14:00|2027-03-05T17:00|90|U-3,U-4|RANDOM|EASY:1:4,HARD:8:2";

    private Exam sample() {
        return new Exam("E-7", "C-2", "Final",
                LocalDateTime.of(2027, 3, 5, 14, 0),
                LocalDateTime.of(2027, 3, 5, 17, 0),
                90, List.of("U-3", "U-4"), PaperMode.RANDOM,
                List.of(new PaperRule(Difficulty.EASY, 1, 4),
                        new PaperRule(Difficulty.HARD, 8, 2)));
    }

    @Test
    void writesTheExpectedLine() {
        assertEquals(LINE, sample().toFileLine());
    }

    @Test
    void lineSurvivesRoundTrip() throws InvalidInputException {
        assertEquals(LINE, Exam.fromFileLine(LINE).toFileLine());
    }

    @Test
    void rejectsBadLines() {
        assertThrows(InvalidInputException.class,
                () -> Exam.fromFileLine("E-7|C-2|Final"));
        assertThrows(InvalidInputException.class,
                () -> Exam.fromFileLine(LINE.replace("|90|", "|ninety|")));
        assertThrows(InvalidInputException.class,
                () -> Exam.fromFileLine(LINE.replace("RANDOM", "LUCKY")));
    }

    @Test
    void matchesAnyDetail() {
        Exam exam = sample();

        assertTrue(exam.matches("Fin"));
        assertTrue(exam.matches("C-2"));
        assertTrue(exam.matches("U-3"));
        assertFalse(exam.matches("Midterm"));
    }
}
