package vigil.service;

import vigil.exception.ExamAlreadySubmittedException;
import vigil.exception.ExamNotAvailableException;
import vigil.model.Answer;
import vigil.model.Attempt;
import vigil.model.AttemptStatus;
import vigil.model.Exam;
import vigil.storage.DataStore;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/** Owner: member 3. Starts, resumes, saves and submits a student's attempt. */
public class AttemptService {

    public static final int AUTOSAVE_SECONDS = 5;

    private final ExamService examService = new ExamService();


    /** Starts a new attempt, or returns the saved one after a crash. */
    public Attempt startOrResume(Exam exam, String studentId)
            throws ExamNotAvailableException, ExamAlreadySubmittedException, IOException {
        LocalDateTime now = LocalDateTime.now();
        examService.checkCanStart(exam, studentId, now);
        return openAttempt(exam.getId(), studentId, exam.getDurationMinutes(), exam.getEnd(), now);
    }



    /** The rules of startOrResume, without an Exam object, so they can be tested alone. */
    Attempt openAttempt(String examId, String studentId, int durationMinutes,
                        LocalDateTime examEnd, LocalDateTime now)
            throws ExamAlreadySubmittedException, IOException {
        int secondsUntilEnd = (int) Duration.between(now, examEnd).getSeconds();

        for (Attempt saved : loadAttempts(examId)) {
            if (saved.getStudentId().equals(studentId)) {
                if (saved.getStatus() == AttemptStatus.SUBMITTED) {
                    throw new ExamAlreadySubmittedException("This exam is already submitted.");
                }
                saved.setRemainingSeconds(Math.min(saved.getRemainingSeconds(), secondsUntilEnd));
                return saved;
            }
        }

        int seconds = Math.min(durationMinutes * 60, secondsUntilEnd);
        Attempt attempt = new Attempt(examId, studentId, seconds);
        saveAttempt(attempt);
        return attempt;
    }



    public void answer(Attempt attempt, String questionId, String response)
            throws ExamAlreadySubmittedException {
        attempt.putAnswer(new Answer(questionId, response));
    }

    /** Locked, so an older autosave can never overwrite a submission. */
    public void autosave(Attempt attempt) throws IOException {
        synchronized (attempt) {
            saveAttempt(attempt);
        }
    }

    /** If saving fails, the attempt stays submitted and the next autosave tries again. */
    public void submit(Attempt attempt) throws ExamAlreadySubmittedException, IOException {
        synchronized (attempt) {
            attempt.markSubmitted();
            saveAttempt(attempt);
        }
    }



    // The only two methods that use DataStore. The test replaces them with a pretend storage.

    List<Attempt> loadAttempts(String examId) throws IOException {
        return DataStore.getInstance().loadAttempts(examId);
    }

    void saveAttempt(Attempt attempt) throws IOException {
        DataStore.getInstance().saveAttempt(attempt);
    }


}