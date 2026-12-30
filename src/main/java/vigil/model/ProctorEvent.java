package vigil.model;

import vigil.exception.InvalidInputException;
import vigil.storage.FileHandler;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/** Owner: member 3. One suspicious thing a student did during an exam. */
public abstract class ProctorEvent implements FileStorable {

    private final LocalDateTime time;
    private final String studentId;
    private final String examId;

    protected ProctorEvent(LocalDateTime time, String studentId, String examId) {
        this.time = time;
        this.studentId = studentId;
        this.examId = examId;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getExamId() {
        return examId;
    }

    public abstract int getSeverity();

    /** Turns a saved line such as EVENT|FOCUS_LOST|2027-01-10T10:07:31 back into an event. */
    public static ProctorEvent fromFileLine(String line, String studentId, String examId)
            throws InvalidInputException {
        String[] parts = FileHandler.split(line);
        if (parts.length != 3 || !parts[0].equals("EVENT")) {
            throw new InvalidInputException("Not an event line: " + line);
        }

        LocalDateTime time;
        try {
            time = LocalDateTime.parse(parts[2]);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Bad event time: " + parts[2]);
        }

        switch (parts[1]) {
            case "FOCUS_LOST":
                return new FocusLostEvent(time, studentId, examId); //returning if switched window
            case "FULLSCREEN_EXIT":
                return new FullscreenExitEvent(time, studentId, examId); //returning if exitted or minimized
            case "CLIPBOARD":
                return new ClipboardEvent(time, studentId, examId); //returning if copy pasted something
            default:
                throw new InvalidInputException("Unknown event type: " + parts[1]);
        }
    }
}