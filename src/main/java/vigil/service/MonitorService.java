package vigil.service;

import vigil.model.Attempt;
import vigil.storage.DataStore;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Owner: member 3. Reads the saved attempts every few seconds and tells the observers. */
public class MonitorService {

    public static final int REFRESH_SECONDS = 3;

    private final List<ExamObserver> observers = new CopyOnWriteArrayList<>();

    /** The thread that is watching now, or null when nothing is being watched. */
    private volatile Thread worker;


    public void addObserver(ExamObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(ExamObserver observer) {
        observers.remove(observer);
    }



    /** Watches one exam. If another exam was being watched, that stops first. */
    public synchronized void start(String examId) {
        stop();
        worker = new Thread(() -> watch(examId));
        worker.setDaemon(true);
        worker.start();
    }

    public synchronized void stop() {
        Thread old = worker;
        worker = null;
        if (old != null) {
            old.interrupt();
        }
    }


    /** The loop. It runs on the background thread until stop() or another start(). */
    private void watch(String examId) {
        while (isCurrentWorker()) {
            try {
                tellObservers(loadAttempts(examId));
            } catch (IOException e) {
                System.err.println("Could not read the attempts: " + e.getMessage());
            }
            try {
                Thread.sleep(refreshMillis());
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    private void tellObservers(List<Attempt> attempts) {
        for (Attempt attempt : attempts) {
            for (ExamObserver observer : observers) {
                if (isCurrentWorker()) {
                    observer.update(attempt);
                }
            }
        }
    }

    private boolean isCurrentWorker() {
        return Thread.currentThread() == worker;
    }



    // The test replaces these two, so it needs no DataStore and no 3-second waits.

    List<Attempt> loadAttempts(String examId) throws IOException {
        return DataStore.getInstance().loadAttempts(examId);
    }

    long refreshMillis() {
        return REFRESH_SECONDS * 1000L;
    }
}
