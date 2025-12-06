package monange.budget.application.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;

public class ScheduleUtils {

    /** Adjusts for day-of-month overflow for monthly recurrence */
    public static LocalDate adjustDayOfMonth(LocalDate date, int desiredDay) {
        YearMonth ym = YearMonth.of(date.getYear(), date.getMonth());
        int day = Math.min(desiredDay, ym.lengthOfMonth());
        return LocalDate.of(date.getYear(), date.getMonth(), day);
    }

    /** Adjusts weekends: next business day if same month, else previous business day */
    public static LocalDate adjustBusinessDay(LocalDate date) {
        if (date.getDayOfWeek() == DayOfWeek.SATURDAY) {
            LocalDate next = date.plusDays(2);
            if (next.getMonth() == date.getMonth()) return next;
            else return date.minusDays(1);
        } else if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            LocalDate next = date.plusDays(1);
            if (next.getMonth() == date.getMonth()) return next;
            else return date.minusDays(2);
        }
        return date;
    }
}
