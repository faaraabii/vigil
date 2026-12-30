package vigil.model;

import java.time.LocalDateTime;
import vigil.storage.FileHandler;

/** Owner: member 3. */
public class FullscreenExitEvent extends ProctorEvent {

    public FullscreenExitEvent(LocalDateTime time, String studentId, String examId) {
        super(time, studentId, examId);
    }

    @Override
    public int getSeverity() {
        return 2;
    }

    @Override
    public String toFileLine() {
        return FileHandler.join("EVENT", "FULLSCREEN_EXIT", getTime().toString());
    }
}
