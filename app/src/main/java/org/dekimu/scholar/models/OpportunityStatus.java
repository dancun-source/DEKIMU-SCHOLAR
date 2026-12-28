package org.dekimu.scholar.models;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Opportunity status is derived from the supplied deadline date.
 * Missing or ambiguous deadline information is never presented as "open forever":
 * rolling/open deadlines are OPEN, unparseable future information is UPCOMING.
 */
public final class OpportunityStatus {

    public static final String OPEN = "OPEN";
    public static final String CLOSING_SOON = "CLOSING SOON";
    public static final String CLOSED = "CLOSED";
    public static final String UPCOMING = "UPCOMING";

    private OpportunityStatus() {}

    public static String from(String deadline) {
        if (deadline == null || deadline.trim().isEmpty()) {
            return OPEN;
        }
        String value = deadline.trim();
        String lower = value.toLowerCase(Locale.US);
        if (lower.contains("rolling") || lower.equals("open") || lower.contains("ongoing")) {
            return OPEN;
        }

        Date parsed = parseDeadline(value);
        if (parsed == null) {
            return UPCOMING;
        }

        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        if (parsed.before(today.getTime())) {
            return CLOSED;
        }

        long days = (long) Math.ceil((parsed.getTime() - today.getTimeInMillis()) / 86_400_000.0);
        return days <= 30 ? CLOSING_SOON : UPCOMING;
    }

    private static Date parseDeadline(String value) {
        String cleaned = value.replaceFirst("^[^:]*:\\s*", "").trim();
        cleaned = cleaned.replaceAll("\\s*\\(.*?\\)\\s*", " ").trim();

        String[] formats = {
                "dd MMM yyyy", "d MMM yyyy",
                "dd MMMM yyyy", "d MMMM yyyy",
                "MMM yyyy", "MMMM yyyy"
        };
        for (String format : formats) {
            try {
                return new SimpleDateFormat(format, Locale.US).parse(cleaned);
            } catch (ParseException ignored) {
                // try next format
            }
        }

        // Handles compact forms such as "Dec / Jan" without inventing a display date.
        String firstToken = cleaned.split("/")[0].trim().split("\\s+")[0];
        Integer month = monthNumber(firstToken);
        if (month != null) {
            Calendar candidate = Calendar.getInstance();
            int year = candidate.get(Calendar.YEAR);
            if (month < candidate.get(Calendar.MONTH) + 1) {
                year += 1;
            }
            candidate.clear();
            candidate.set(year, month - 1, 1);
            return candidate.getTime();
        }
        return null;
    }

    private static Integer monthNumber(String token) {
        String[] names = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        String lower = token.toLowerCase(Locale.US);
        for (int i = 0; i < names.length; i++) {
            if (lower.startsWith(names[i].toLowerCase(Locale.US))) {
                return i + 1;
            }
        }
        return null;
    }
}
