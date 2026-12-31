package vigil.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vigil.model.Attempt;
import vigil.model.ClipboardEvent;
import vigil.model.FocusLostEvent;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ProctorServiceTest {

    private final LocalDateTime time = LocalDateTime.of(2027, 1, 10, 10, 7, 31);
    private final FocusLostEvent focusLost = new FocusLostEvent(time, "S-12", "E-1");
    private final ClipboardEvent clipboard = new ClipboardEvent(time, "S-12", "E-1");

    private ProctorService service;
    private Attempt attempt;

    /** A pretend screen. It only remembers what it was told. */
    private static class FakeScreen implements ExamObserver {
        private final List<Attempt> updates = new ArrayList<>();
        private int lastLevel;

        @Override
        public void update(Attempt attempt) {
            updates.add(attempt);
            lastLevel = attempt.getSuspicionLevel();
        }
    }

    @BeforeEach
    void setUp() {
        service = new ProctorService();
        attempt = new Attempt("E-1", "S-12", 1740);
    }

    @Test
    void theEventIsSavedInTheAttempt() {
        service.record(attempt, focusLost);
        assertEquals(1, attempt.getEvents().size());
        assertEquals(3, attempt.getSuspicionLevel());
    }

    @Test
    void everyObserverIsToldAfterTheEventIsSaved() {
        FakeScreen first = new FakeScreen();
        FakeScreen second = new FakeScreen();
        service.addObserver(first);
        service.addObserver(second);

        service.record(attempt, focusLost);
        service.record(attempt, clipboard);

        for (FakeScreen screen : List.of(first, second)) {
            assertEquals(2, screen.updates.size());
            assertSame(attempt, screen.updates.get(0));
            assertEquals(4, screen.lastLevel);
        }
    }

    @Test
    void aRemovedObserverIsNotTold() {
        FakeScreen screen = new FakeScreen();
        service.addObserver(screen);
        service.removeObserver(screen);
        service.record(attempt, focusLost);
        assertEquals(0, screen.updates.size());
    }

    @Test
    void addingTheSameObserverTwiceTellsItOnce() {
        FakeScreen screen = new FakeScreen();
        service.addObserver(screen);
        service.addObserver(screen);
        service.record(attempt, focusLost);
        assertEquals(1, screen.updates.size());
    }

    @Test
    void nobodyIsToldAfterSubmission() throws Exception {
        FakeScreen screen = new FakeScreen();
        service.addObserver(screen);
        attempt.markSubmitted();
        service.record(attempt, focusLost);
        assertEquals(0, attempt.getEvents().size());
        assertEquals(0, screen.updates.size());
    }

    @Test
    void anObserverCanRemoveItselfWhileBeingTold() {
        FakeScreen screen = new FakeScreen();
        ExamObserver oneTime = new ExamObserver() {
            @Override
            public void update(Attempt attempt) {
                service.removeObserver(this);
            }
        };
        service.addObserver(oneTime);
        service.addObserver(screen);
        service.record(attempt, focusLost);
        service.record(attempt, focusLost);
        assertEquals(2, screen.updates.size());
    }
}
