package vigil.util;

import vigil.exception.InvalidInputException;
import java.time.*;
import java.time.format.*;

/** Owner: member 2. */
public final class DateUtil {

    private DateUtil() { }

    public static LocalDateTime parse(String text) throws InvalidInputException {
        try{
            LocalDateTime parsed = LocalDateTime.parse(text);
            return parsed;
        }

        catch(DateTimeParseException e){
            throw new InvalidInputException("Date is corrupted.");
        }

    }

    public static String format(LocalDateTime time) {
            return time.toString();
    }
}
