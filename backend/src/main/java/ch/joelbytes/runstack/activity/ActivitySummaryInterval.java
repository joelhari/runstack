package ch.joelbytes.runstack.activity;

import java.util.Locale;

public enum ActivitySummaryInterval {
    DAY,
    WEEK,
    MONTH;

    public static ActivitySummaryInterval from(String value) {
        try {
            return valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new IllegalArgumentException(
                    "interval must be either 'day', 'week' or 'month'", exception);
        }
    }
}
