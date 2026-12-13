package com.stockexa.util;



import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

public class MarketHoursUtil {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final LocalTime MARKET_OPEN = LocalTime.of(9, 15);
    private static final LocalTime MARKET_CLOSE = LocalTime.of(15, 30);

    /** Returns true only Mon-Fri between 9:15 AM and 3:30 PM IST.
     *  Does NOT account for NSE holidays yet — add a holiday table later if needed. */
    public static boolean isMarketOpen() {
        LocalDateTime now = LocalDateTime.now(IST);
        DayOfWeek day = now.getDayOfWeek();

        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            return false;
        }

        LocalTime time = now.toLocalTime();
        return !time.isBefore(MARKET_OPEN) && !time.isAfter(MARKET_CLOSE);
    }

    public static LocalDate todayIST() {
        return LocalDate.now(IST);
    }
}
