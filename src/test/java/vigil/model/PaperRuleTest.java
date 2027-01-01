package vigil.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PaperRuleTest {

    @Test
    void keepsWhatItWasGiven() {
        PaperRule rule = new PaperRule(Difficulty.EASY, 2, 3);

        assertEquals(Difficulty.EASY, rule.getDifficulty());
        assertEquals(2, rule.getMarks());
        assertEquals(3, rule.getCount());
    }
}
