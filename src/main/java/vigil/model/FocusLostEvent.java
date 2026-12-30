package vigil.model;

import java.time.LocalDateTime;

import vigil.storage.FileHandler;

import java.time.LocalDateTime;

/** Owner: member 3. */
public class FocusLostEvent extends ProctorEvent {

    public FocusLostEvent(LocalDateTime time, String studentId, String examId) {
        super(time, studentId, examId);
    }

    @Override
    public int getSeverity() {
        return 3;
    }

    @Override
    public String toFileLine() {
        return FileHandler.join("EVENT", "FOCUS_LOST", getTime().toString());
    }
}
