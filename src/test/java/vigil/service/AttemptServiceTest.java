package vigil.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vigil.exception.ExamAlreadySubmittedException;
import vigil.exception.InvalidInputException;
import vigil.model.Attempt;
import vigil.model.AttemptStatus;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttemptServiceTest {

    private static final LocalDateTime TEN = LocalDateTime.of(2027, 1, 10, 10, 0);
    private static final LocalDateTime NOON = LocalDateTime.of(2027, 1, 10, 12, 0);

    /** Student id -> the lines of that student's file. It outlives a service, like a real disk. */
    private final Map<String, List<String>> disk = new ConcurrentHashMap<>();

    private AttemptService service;

    /** The real AttemptService, but its two storage methods use the map instead of DataStore. */
    private class ServiceWithPretendDisk extends AttemptService {
        @Override
        List<Attempt> loadAttempts(String examId) throws IOException {
            List<Attempt> attempts = new ArrayList<>();
            for (Map.Entry<String, List<String>> file : disk.entrySet()) {
                try {
                    attempts.add(Attempt.fromFileLines(examId, file.getKey(), file.getValue()));
                } catch (InvalidInputException e) {
                    throw new IOException(e);
                }
            }
            return attempts;
        }

        @Override
        void saveAttempt(Attempt attempt) throws IOException {
            disk.put(attempt.getStudentId(), attempt.toFileLines());
        }
    }

    @BeforeEach
    void setUp() {
        service = new ServiceWithPretendDisk();
    }

    /** A 60-minute exam that is open until 12:00. */
    private Attempt open(String studentId, LocalDateTime now) throws Exception {
        return service.openAttempt("E-1", studentId, 60, NOON, now);
    }

    private String savedStatusLine(String studentId) {
        return disk.get(studentId).get(0);
    }

    @Test
    void aNewAttemptGetsTheFullTimeAndIsSavedAtOnce() throws Exception {
        Attempt attempt = open("S-12", TEN);
        assertEquals(3600, attempt.getRemainingSeconds());
        assertEquals("STATUS|IN_PROGRESS|3600", savedStatusLine("S-12"));
    }

    @Test
    void startingTenMinutesBeforeTheEndGivesTenMinutes() throws Exception {
        assertEquals(600, open("S-12", NOON.minusMinutes(10)).getRemainingSeconds());
    }

    @Test
    void afterACrashTheAnswersAndTimeComeBack() throws Exception {
        Attempt attempt = open("S-12", TEN);
        service.answer(attempt, "Q-7", "2");
        attempt.setRemainingSeconds(1740);
        service.autosave(attempt);

        service = new ServiceWithPretendDisk();
        Attempt resumed = open("S-12", TEN.plusMinutes(40));

        assertEquals("2", resumed.getAnswers().get("Q-7").getResponse());
        assertEquals(1740, resumed.getRemainingSeconds());
    }

    @Test
    void aResumedAttemptNeverRunsPastTheEndOfTheExam() throws Exception {
        open("S-12", TEN);
        assertEquals(300, open("S-12", NOON.minusMinutes(5)).getRemainingSeconds());
    }

    @Test
    void anotherStudentGetsTheirOwnAttempt() throws Exception {
        service.answer(open("S-12", TEN), "Q-7", "2");
        Attempt other = open("S-13", TEN);
        assertEquals("S-13", other.getStudentId());
        assertTrue(other.getAnswers().isEmpty());
        assertEquals(2, disk.size());
    }

    @Test
    void aSubmittedExamCannotBeOpenedAnsweredOrSubmittedAgain() throws Exception {
        Attempt attempt = open("S-12", TEN);
        service.submit(attempt);
        assertEquals("STATUS|SUBMITTED|3600", savedStatusLine("S-12"));
        assertThrows(ExamAlreadySubmittedException.class, () -> open("S-12", TEN));
        assertThrows(ExamAlreadySubmittedException.class, () -> service.answer(attempt, "Q-7", "2"));
        assertThrows(ExamAlreadySubmittedException.class, () -> service.submit(attempt));
    }

    @Test
    void ifSavingFailsDuringSubmitTheNextAutosaveSavesTheSubmission() throws Exception {
        boolean[] diskIsFull = {false};
        service = new ServiceWithPretendDisk() {
            @Override
            void saveAttempt(Attempt attempt) throws IOException {
                if (diskIsFull[0]) {
                    throw new IOException("Disk is full");
                }
                super.saveAttempt(attempt);
            }
        };
        Attempt attempt = open("S-12", TEN);

        diskIsFull[0] = true;
        assertThrows(IOException.class, () -> service.submit(attempt));
        assertEquals(AttemptStatus.SUBMITTED, attempt.getStatus());

        diskIsFull[0] = false;
        service.autosave(attempt);
        assertEquals("STATUS|SUBMITTED|3600", savedStatusLine("S-12"));
    }

    /** Autosave has prepared its old lines but not written them yet. Then the student submits. */
    @Test
    void aSlowAutosaveCannotOverwriteASubmission() throws Exception {
        Attempt attempt = open("S-12", TEN);
        CountDownLatch linesAreReady = new CountDownLatch(1);
        AttemptService slow = new ServiceWithPretendDisk() {
            @Override
            void saveAttempt(Attempt attempt) throws IOException {
                List<String> oldLines = attempt.toFileLines();
                linesAreReady.countDown();
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    throw new IOException(e);
                }
                disk.put(attempt.getStudentId(), oldLines);
            }
        };
        Thread autosave = new Thread(() -> {
            try {
                slow.autosave(attempt);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        autosave.start();
        assertTrue(linesAreReady.await(5, TimeUnit.SECONDS));
        service.submit(attempt);
        autosave.join();

        assertEquals("STATUS|SUBMITTED|3600", savedStatusLine("S-12"));
    }
}
