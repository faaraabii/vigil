package vigil.util;

import org.junit.jupiter.api.Test;
import vigil.exception.InvalidInputException;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class DateUtilTest {

    @Test
    void parsesDateAndTime() throws InvalidInputException {
        assertEquals(LocalDateTime.of(2027, 1, 10, 10, 0),
                     DateUtil.parse("2027-01-10T10:00"));
    }

    @Test
    void formattedTextParsesBack() throws InvalidInputException {
        LocalDateTime time = LocalDateTime.of(2027, 1, 10, 10, 7, 31);

        assertEquals(time, DateUtil.parse(DateUtil.format(time)));
    }

    @Test
    void rejectsBadText() {
        assertThrows(InvalidInputException.class, () -> DateUtil.parse("hello"));
        assertThrows(InvalidInputException.class, () -> DateUtil.parse("2027-13-40T10:00"));
    }
}
