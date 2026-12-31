package vigil.util;

import vigil.exception.InvalidInputException;
import java.time.*;
import java.time.format.*;

/** Owner: member 2. */
public final class DateUtil {

    private DateUtil() { }

    public static LocalDateTime parse(String text) throws InvalidInputException {
        try{
            DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a");
            LocalDateTime parsed = LocalDateTime.parse(text, format);

            return parsed;
        }

        catch(DateTimeParseException e){
            throw new InvalidInputException("Date is corrupted.");
        }

    }

    public static String format(LocalDateTime time) {
            DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a");
            String text = time.format(format);

            return text;
    }
}
