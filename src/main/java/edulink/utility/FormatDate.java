package edulink.utility;

import java.time.LocalDateTime;

public class FormatDate {
    public static String transformLocalDateTimeIntoFrenchFormat(LocalDateTime localDateTime) {
        int monthNum = localDateTime.getMonthValue();
        return localDateTime.getYear() + "/" + (monthNum >= 0 && monthNum <= 9 ? "0" + monthNum : monthNum)
            + "/" + localDateTime.getDayOfMonth();
    }
}
