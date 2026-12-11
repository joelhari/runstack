package ch.joelbytes.runstack.activity;

import java.util.Locale;

public enum ActivitySummaryInterval {
    WEEK,
    MONTH;

    public static ActivitySummaryInterval from(String value) {
        try {
            return valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new IllegalArgumentException("interval must be either 'week' or 'month'", exception);
        }
    }
}
