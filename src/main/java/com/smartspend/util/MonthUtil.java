package com.smartspend.util;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

public final class MonthUtil {

    // Utility class: no objects needed
    private MonthUtil() {
    }

    // "2026-12" becomes a YearMonth. Empty or invalid text becomes null (meaning "no filter").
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