package vigil.model;

import vigil.util.DateUtil;
import vigil.storage.FileHandler;
import vigil.exception.InvalidInputException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

/** Owner: member 2. */
public class Exam implements FileStorable, Searchable {
    
    private String id;
    private String courseId;
    private String title;
    private LocalDateTime start;
    private LocalDateTime end;
    private int durationMinutes;
    private List<String> studentIds;
    private PaperMode mode;
    private List<PaperRule> rules;


    public Exam(String id, String courseId, String title, LocalDateTime start, LocalDateTime end,
                int durationMinutes, List<String> studentIds, PaperMode mode, List<PaperRule> rules) {
        this.id = id;
        this.courseId = courseId;
        this.title = title;
        this.start = start;
        this.end = end;
        this.durationMinutes = durationMinutes;
        this.studentIds = studentIds;
        this.mode = mode;
        this.rules = rules;

    }

    public String getId() {
        return this.id;
    }

    public String getCourseId() {
        return this.courseId;
    }

    public String getTitle() {
        return this.title;
    }

    public LocalDateTime getStart() {
        return this.start;
    }

    public LocalDateTime getEnd() {
        return this.end;
    }

    public int getDurationMinutes() {
        return this.durationMinutes;
    }

    public List<String> getStudentIds() {
        return this.studentIds;
    }

    public PaperMode getMode() {
        return this.mode;
    }

    public List<PaperRule> getRules() {
        return this.rules;
    }

    public void setSchedule(LocalDateTime start, LocalDateTime end) {
        this.start = start;
        this.end = end;
    }

    public void setDuration(int minutes) {
        this.durationMinutes = minutes;
    }

    // not necessary but eita crash krle mone rakhis je "no students/rules" case ta chinta kre abar try kris

    public static Exam fromFileLine(String line) throws InvalidInputException {

        try{

        String[] lineElements = FileHandler.split(line);

        String id = lineElements[0];
        String courseId = lineElements[1];
        String title = lineElements[2];

        LocalDateTime start = DateUtil.parse(lineElements[3]);
        LocalDateTime end = DateUtil.parse(lineElements[4]);

        int durationMinutes = Integer.parseInt(lineElements[5]);
        List<String> studentIds = new ArrayList<>();
        if (!lineElements[6].isEmpty()) {
            studentIds.addAll(Arrays.asList(lineElements[6].split(",")));
        }

        PaperMode mode = PaperMode.valueOf(lineElements[7]);

        String[] rulesPrimary = lineElements[8].split(",");
        List<PaperRule> rules = new ArrayList<>();

        for(String elem: rulesPrimary){
            if(elem.isEmpty()) continue;
            String[] ruleString = elem.split(":");
            Difficulty diff = Difficulty.valueOf(ruleString[0]);
            int marks = Integer.parseInt(ruleString[1]);
            int count = Integer.parseInt(ruleString[2]);

            PaperRule rule = new PaperRule(diff, marks, count);
            rules.add(rule);
        }

        Exam exam = new Exam(id, courseId, title, start, end, durationMinutes, studentIds, mode, rules);

        return exam;
        }

        catch(IllegalArgumentException e){
            throw new InvalidInputException("Input is invalid.");
        }

        catch(ArrayIndexOutOfBoundsException e){
            throw new InvalidInputException("Elements are missing.");
        }


    }

    @Override
    public String toFileLine() {

    
        List<String> rulesString = new ArrayList<>();
        for(PaperRule rule: this.rules){
            String ruleString = (rule.getDifficulty().name() + ":" + rule.getMarks() + ":" + rule.getCount());
            rulesString.add(ruleString);
        }

        String s1 = String.join(",", rulesString);
        String s2 = String.join(",", this.studentIds);

        String line = FileHandler.join(this.id, this.courseId, this.title, DateUtil.format(this.start), DateUtil.format(this.end), (this.durationMinutes + ""), s2, this.mode.name(), s1);
        return line;
    }

    @Override
    
    // exam er metadatar konotar shate match holei return true dibe, not only title
    public boolean matches(String keyword) {
        String line = this.toFileLine();

        String[] elements = FileHandler.split(line);

        for(String elem: elements){
            if(elem.contains(keyword)){
                return true;
            }
        }

        return false;

    }
}
