package vigil.service;

import vigil.model.Attempt;
import vigil.model.AttemptStatus;
import vigil.model.ProctorEvent;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Owner: member 3. Saves suspicious events in the attempt and tells every observer. */
public class ProctorService {

    private final List<ExamObserver> observers = new CopyOnWriteArrayList<>();


    /** Adding the same observer twice has no effect. */
    public void addObserver(ExamObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(ExamObserver observer) {
        observers.remove(observer);
    }


    /** Events after submission are ignored, so nobody is told about them. */
    public void record(Attempt attempt, ProctorEvent event) {
        if (attempt.getStatus() == AttemptStatus.SUBMITTED) {
            return;
        }
        attempt.addEvent(event);
        for (ExamObserver observer : observers) {
            observer.update(attempt);
        }
    }
}