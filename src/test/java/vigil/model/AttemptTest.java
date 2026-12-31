package vigil.model;

import org.junit.jupiter.api.Test;
import vigil.exception.ExamAlreadySubmittedException;
import vigil.exception.InvalidInputException;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AttemptTest {

    private final LocalDateTime time = LocalDateTime.of(2027, 1, 10, 10, 7, 31);

    private Attempt newAttempt() {
        return new Attempt("E-1", "S-12", 1740);
    }

    private Attempt saveAndRead(Attempt attempt) throws InvalidInputException {
        return Attempt.fromFileLines("E-1", "S-12", attempt.toFileLines());
    }

    @Test
    void aNewAttemptIsInProgress() {
        assertEquals(AttemptStatus.IN_PROGRESS, newAttempt().getStatus());
    }

    @Test
    void timeNeverGoesBelowZero() {
        Attempt attempt = newAttempt();
        attempt.setRemainingSeconds(-5);
        assertEquals(0, attempt.getRemainingSeconds());
    }

    @Test
    void aNewAnswerReplacesTheOldOne() throws Exception {
        Attempt attempt = newAttempt();
        attempt.putAnswer(new Answer("Q-7", "2"));
        attempt.putAnswer(new Answer("Q-7", "3"));
        assertEquals(1, attempt.getAnswers().size());
        assertEquals("3", attempt.getAnswers().get("Q-7").getResponse());
    }

    @Test
    void severitiesAddUp() {
        Attempt attempt = newAttempt();
        attempt.addEvent(new FocusLostEvent(time, "S-12", "E-1"));
        attempt.addEvent(new ClipboardEvent(time, "S-12", "E-1"));
        assertEquals(4, attempt.getSuspicionLevel());
    }

    @Test
    void nothingChangesAfterSubmission() throws Exception {
        Attempt attempt = newAttempt();
        attempt.markSubmitted();
        attempt.addEvent(new FocusLostEvent(time, "S-12", "E-1"));
        assertEquals(0, attempt.getSuspicionLevel());
        assertThrows(ExamAlreadySubmittedException.class, () -> attempt.putAnswer(new Answer("Q-7", "2")));
        assertThrows(ExamAlreadySubmittedException.class, attempt::markSubmitted);
    }

    @Test
    void changingTheCopiesDoesNotChangeTheAttempt() throws Exception {
        Attempt attempt = newAttempt();
        attempt.putAnswer(new Answer("Q-7", "2"));
        attempt.addEvent(new ClipboardEvent(time, "S-12", "E-1"));
        attempt.getAnswers().clear();
        attempt.getEvents().clear();
        assertEquals(1, attempt.getAnswers().size());
        assertEquals(1, attempt.getEvents().size());
    }

    @Test
    void aSubmittedAttemptSurvivesSavingAndReading() throws Exception {
        String trickyText = "a | b\nsecond line";
        Attempt attempt = newAttempt();
        attempt.putAnswer(new Answer("Q-7", "2"));
        attempt.putAnswer(new Answer("Q-9", trickyText));
        attempt.addEvent(new FocusLostEvent(time, "S-12", "E-1"));
        attempt.markSubmitted();

        Attempt back = saveAndRead(attempt);
        assertEquals(AttemptStatus.SUBMITTED, back.getStatus());
        assertEquals(1740, back.getRemainingSeconds());
        assertEquals("2", back.getAnswers().get("Q-7").getResponse());
        assertEquals(trickyText, back.getAnswers().get("Q-9").getResponse());
        assertEquals(3, back.getSuspicionLevel());
        assertEquals(time, back.getEvents().get(0).getTime());
    }

    @Test
    void oneBadLineDoesNotLoseTheExam() throws Exception {
        Attempt back = Attempt.fromFileLines("E-1", "S-12",
                List.of("STATUS|IN_PROGRESS|60", "EVENT|DANCING|yesterday", "rubbish", "ANSWER|Q-7|2"));
        assertEquals(1, back.getAnswers().size());
        assertEquals(0, back.getEvents().size());
    }

    @Test
    void aMissingOrBrokenStatusIsRejected() {
        for (String bad : List.of("ANSWER|Q-7|2", "STATUS|SLEEPING|60", "STATUS|IN_PROGRESS|soon")) {
            assertThrows(InvalidInputException.class,
                    () -> Attempt.fromFileLines("E-1", "S-12", List.of(bad)));
        }
    }
}
