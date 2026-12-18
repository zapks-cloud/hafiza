package com.zaid.hafiza.util;

import java.util.Calendar;
import java.util.Locale;

/**
 * Relative Arabic time with Latin digits, e.g. "قبل 6 دقائق".
 * Android's DateUtils follows the locale's digit set, and this app keeps Latin digits everywhere.
 */
public final class TimeAgo {

    private static final String[] MONTHS = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};

    private TimeAgo() { }

    public static String format(long timestamp, long now) {
        long diff = Math.max(0, now - timestamp);
        long minutes = diff / 60_000L;
        if (minutes < 1) return "الآن";
        if (minutes == 1) return "قبل دقيقة";
        if (minutes == 2) return "قبل دقيقتين";
        if (minutes < 60) return "قبل " + minutes + " دقيقة";

        long hours = minutes / 60;
        if (hours == 1) return "قبل ساعة";
        if (hours == 2) return "قبل ساعتين";
        if (hours < 24) return "قبل " + hours + " ساعة";

        long days = hours / 24;
        if (days == 1) return "أمس";
        if (days == 2) return "قبل يومين";
        if (days < 7) return "قبل " + days + " أيام";

        Calendar then = Calendar.getInstance(Locale.ROOT);
        then.setTimeInMillis(timestamp);
        Calendar current = Calendar.getInstance(Locale.ROOT);
        current.setTimeInMillis(now);
        String day = String.valueOf(then.get(Calendar.DAY_OF_MONTH));
        if (then.get(Calendar.YEAR) == current.get(Calendar.YEAR)) {
            return day + " " + MONTHS[then.get(Calendar.MONTH)];
        }
        return day + " " + MONTHS[then.get(Calendar.MONTH)] + " " + then.get(Calendar.YEAR);
    }
}
