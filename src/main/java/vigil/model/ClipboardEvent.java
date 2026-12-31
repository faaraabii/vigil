package vigil.model;

import java.time.LocalDateTime;
import vigil.storage.FileHandler;

/** Owner: member 3. */
public class ClipboardEvent extends ProctorEvent {

    public ClipboardEvent(LocalDateTime time, String studentId, String examId) {
        super(time, studentId, examId);
    }

    @Override
    public int getSeverity() {
        return 1;
    }

    @Override
    public String toFileLine() {
        return FileHandler.join("EVENT", "CLIPBOARD", getTime().toString());
    }
}
