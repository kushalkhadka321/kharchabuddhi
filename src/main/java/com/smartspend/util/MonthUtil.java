package com.smartspend.util;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

public final class MonthUtil {

    
    private MonthUtil() {
    }

    
    public static YearMonth parse(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return YearMonth.parse(text.trim());
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
