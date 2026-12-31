package vigil.model;

import vigil.exception.ExamAlreadySubmittedException;
import vigil.exception.InvalidInputException;
import vigil.storage.FileHandler;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Owner: member 3. One student's whole exam: answers, time left, status and suspicious events. */
public class Attempt {

    private final String examId;
    private final String studentId;
    private int remainingSeconds;
    private AttemptStatus status;
    private final Map<String, Answer> answers = new LinkedHashMap<>();
    private final List<ProctorEvent> events = new ArrayList<>();


    public Attempt(String examId, String studentId, int remainingSeconds) {
        this.examId = examId;
        this.studentId = studentId;
        this.remainingSeconds = Math.max(0, remainingSeconds);
        this.status = AttemptStatus.IN_PROGRESS;
    }

    public String getExamId() {
        return examId;
    }

    public String getStudentId() {
        return studentId;
    }

    public synchronized AttemptStatus getStatus() {
        return status;
    }

    public synchronized int getRemainingSeconds() {
        return remainingSeconds;
    }

    public synchronized void setRemainingSeconds(int seconds) {
        remainingSeconds = Math.max(0, seconds);
    }


    /** A copy, so nobody outside can change the real answers. */
    public synchronized Map<String, Answer> getAnswers() {
        return new LinkedHashMap<>(answers);
    }

    /** Saves an answer. A new answer to the same question replaces the old one. */
    public synchronized void putAnswer(Answer answer) throws ExamAlreadySubmittedException {
        if (status == AttemptStatus.SUBMITTED) {
            throw new ExamAlreadySubmittedException("This exam is already submitted.");
        }
        answers.put(answer.getQuestionId(), answer);
    }


    /** A copy, so nobody outside can change the real events. */
    public synchronized List<ProctorEvent> getEvents() {
        return new ArrayList<>(events);
    }

    /** Events after submission are ignored. */
    public synchronized void addEvent(ProctorEvent event) {
        if (status == AttemptStatus.IN_PROGRESS) {
            events.add(event);
        }
    }

    public synchronized int getSuspicionLevel() {
        int total = 0;
        for (ProctorEvent event : events) {
            total = total + event.getSeverity();
        }
        return total;
    }

    public synchronized void markSubmitted() throws ExamAlreadySubmittedException {
        if (status == AttemptStatus.SUBMITTED) {
            throw new ExamAlreadySubmittedException("This exam is already submitted.");
        }
        status = AttemptStatus.SUBMITTED;
    }


    /** Turns this attempt into lines of text for its file. */
    public synchronized List<String> toFileLines() {
        List<String> lines = new ArrayList<>();
        lines.add(FileHandler.join("STATUS", status.name(), String.valueOf(remainingSeconds)));
        for (Answer answer : answers.values()) {
            lines.add(FileHandler.join("ANSWER", answer.getQuestionId(), answer.getResponse()));
        }
        for (ProctorEvent event : events) {
            lines.add(event.toFileLine());
        }
        return lines;
    }

    
    /** Builds an attempt from its saved lines. One bad answer or event is skipped, not the whole exam. */
    public static Attempt fromFileLines(String examId, String studentId, List<String> lines)
            throws InvalidInputException {
        Attempt attempt = new Attempt(examId, studentId, 0);
        boolean statusFound = false;

        for (String line : lines) {
            String[] parts = FileHandler.split(line);
            if (parts[0].equals("STATUS") && parts.length == 3) {
                try {
                    attempt.status = AttemptStatus.valueOf(parts[1]);
                    attempt.setRemainingSeconds(Integer.parseInt(parts[2]));
                } catch (IllegalArgumentException e) {
                    throw new InvalidInputException("Bad status line: " + line);
                }
                statusFound = true;
            } else if (parts[0].equals("ANSWER") && parts.length == 3) {
                attempt.answers.put(parts[1], new Answer(parts[1], parts[2]));
            } else if (parts[0].equals("EVENT")) {
                try {
                    attempt.events.add(ProctorEvent.fromFileLine(line, studentId, examId));
                } catch (InvalidInputException e) {
                    System.err.println("Skipped a bad line: " + e.getMessage());
                }
            } else {
                System.err.println("Skipped a bad line: " + line);
            }
        }

        if (!statusFound) {
            throw new InvalidInputException("No status line for student " + studentId);
        }
        return attempt;
    }
}


