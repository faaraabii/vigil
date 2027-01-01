package vigil.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import vigil.model.Attempt;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MonitorServiceTest {

    /** The "saved" time left. A test changes it to pretend that the student autosaved. */
    private volatile int savedSeconds = 3600;
    private volatile boolean diskIsBroken = false;

    /** What the fake observer was told, in order. */
    private final BlockingQueue<Attempt> seen = new LinkedBlockingQueue<>();
    private final ExamObserver observer = seen::add;

    private MonitorService monitor = new FastMonitor();

    /** The real MonitorService, but with a pretend disk and a very short wait. */
    private class FastMonitor extends MonitorService {
        @Override
        List<Attempt> loadAttempts(String examId) throws IOException {
            if (diskIsBroken) {
                throw new IOException("pretend disk error");
            }
            return List.of(new Attempt(examId, "S-12", savedSeconds));
        }

        @Override
        long refreshMillis() {
            return 20;
        }
    }

    @AfterEach
    void stopTheThread() {
        monitor.stop();
    }

    /** Waits for the next update, but never more than 5 seconds. */
    private Attempt nextUpdate() throws InterruptedException {
        Attempt attempt = seen.poll(5, TimeUnit.SECONDS);
        assertNotNull(attempt, "The observer was not told anything");
        return attempt;
    }

    /** Lets a call that was already running finish, then checks that no more arrive. */
    private void assertNoMoreUpdates() throws InterruptedException {
        Thread.sleep(100);
        seen.clear();
        assertNull(seen.poll(200, TimeUnit.MILLISECONDS));
    }

    @Test
    void aSavedAttemptReachesTheObserver() throws Exception {
        monitor.addObserver(observer);
        monitor.start("E-1");
        Attempt attempt = nextUpdate();
        assertEquals("E-1", attempt.getExamId());
        assertEquals("S-12", attempt.getStudentId());
    }

    @Test
    void laterChangesReachTheObserverToo() throws Exception {
        monitor.addObserver(observer);
        monitor.start("E-1");
        assertEquals(3600, nextUpdate().getRemainingSeconds());
        savedSeconds = 1740;
        int seconds = 3600;
        while (seconds == 3600) {
            seconds = nextUpdate().getRemainingSeconds();
        }
        assertEquals(1740, seconds);
    }

    @Test
    void afterStopTheObserverIsNotCalledAgain() throws Exception {
        monitor.addObserver(observer);
        monitor.start("E-1");
        nextUpdate();
        monitor.stop();
        assertNoMoreUpdates();
    }

    @Test
    void aRemovedObserverIsNotCalledAgain() throws Exception {
        monitor.addObserver(observer);
        monitor.addObserver(observer);
        monitor.start("E-1");
        nextUpdate();
        monitor.removeObserver(observer);
        assertNoMoreUpdates();
    }

    @Test
    void oneFailedReadDoesNotEndTheMonitoring() throws Exception {
        monitor.addObserver(observer);
        monitor.start("E-1");
        nextUpdate();
        diskIsBroken = true;
        assertNoMoreUpdates();
        diskIsBroken = false;
        nextUpdate();
    }

    @Test
    void startingAnotherExamStopsTheFirstOneEvenDuringASlowRead() throws Exception {
        CountDownLatch readingE1 = new CountDownLatch(1);
        CountDownLatch finishE1 = new CountDownLatch(1);
        monitor = new FastMonitor() {
            @Override
            List<Attempt> loadAttempts(String examId) throws IOException {
                if (examId.equals("E-1")) {
                    readingE1.countDown();
                    boolean finished = false;
                    while (!finished) {
                        try {
                            finished = finishE1.await(5, TimeUnit.SECONDS);
                        } catch (InterruptedException e) {
                            // A slow read that does not notice the interrupt.
                        }
                    }
                }
                return super.loadAttempts(examId);
            }
        };
        monitor.addObserver(observer);
        monitor.start("E-1");
        assertTrue(readingE1.await(5, TimeUnit.SECONDS));
        monitor.start("E-2");
        finishE1.countDown();
        for (int i = 0; i < 10; i++) {
            assertEquals("E-2", nextUpdate().getExamId());
        }
    }

    @Test
    void itRunsOnADaemonThreadSoItCannotKeepTheAppOpen() throws Exception {
        BlockingQueue<Thread> threads = new LinkedBlockingQueue<>();
        monitor.addObserver(attempt -> threads.add(Thread.currentThread()));
        monitor.start("E-1");
        Thread thread = threads.poll(5, TimeUnit.SECONDS);
        assertNotNull(thread);
        assertTrue(thread.isDaemon());
        assertFalse(thread == Thread.currentThread());
    }
}
