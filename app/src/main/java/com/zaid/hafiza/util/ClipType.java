package com.zaid.hafiza.util;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;

import com.zaid.hafiza.R;

import java.util.regex.Pattern;
import java.util.Locale;

/** The five kinds of thing the archive holds, with their Arabic label and accent colour. */
public enum ClipType {
    TEXT("TEXT", R.string.type_text, R.color.type_text),
    LINK("LINK", R.string.type_link, R.color.type_link),
    NUMBER("NUMBER", R.string.type_number, R.color.type_number),
    EMAIL("EMAIL", R.string.type_email, R.color.type_email),
    CODE("CODE", R.string.type_code, R.color.type_code);

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[a-zA-Z]{2,}$");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("^[+()\\d\\s\\-]{4,24}$");
    private static final Pattern LATIN_ONLY = Pattern.compile("^[\\x20-\\x7F\\r\\n\\t]+$");

    public final String key;
    @StringRes public final int label;
    @ColorRes public final int color;

    ClipType(String key, int label, int color) {
        this.key = key;
        this.label = label;
        this.color = color;
    }

    public static ClipType detect(String text) {
        if (text == null) return TEXT;
        String t = text.trim();
        if (t.isEmpty()) return TEXT;
        String lower = t.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("www.")) return LINK;
        if (EMAIL_PATTERN.matcher(t).matches()) return EMAIL;
        if (NUMBER_PATTERN.matcher(t).matches() && t.replaceAll("[^0-9]", "").length() >= 4) return NUMBER;
        if (LATIN_ONLY.matcher(t).matches() && (t.contains("\n") || t.contains(";") || t.contains("{")
                || t.contains("}") || t.contains("=") || t.contains("(") || t.contains("$")
                || t.contains("#") || t.contains("--") || t.contains("&&") || t.contains("|")
                || t.contains("//") || t.contains("</"))) return CODE;
        return TEXT;
    }

    public static ClipType fromKey(String key) {
        if (key != null) {
            for (ClipType type : values()) if (type.key.equals(key)) return type;
        }
        return TEXT;
    }
}
