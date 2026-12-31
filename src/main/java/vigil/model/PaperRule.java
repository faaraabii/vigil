package vigil.model;

/** Owner: member 2. Pick `count` questions of this difficulty that are worth `marks` each. */
public class PaperRule {

    private final Difficulty difficulty;
    private final int marks;
    private final int count;


    public PaperRule(Difficulty difficulty, int marks, int count) {
        this.difficulty = difficulty;
        this.marks = marks;
        this.count = count;
    }

    public Difficulty getDifficulty() {
        return this.difficulty;
    }

    public int getMarks() {
        return this.marks;
    }

    public int getCount() {
        return this.count;
    }
}
