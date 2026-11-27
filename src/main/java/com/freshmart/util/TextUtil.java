package com.freshmart.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Small text helpers for drawing menus, tables and the invoice.
 */
public final class TextUtil {

    private TextUtil() {
        // utility class, no instances
    }

    /** Cuts text that is too long for its column and adds "..". */
    public static String fit(String text, int width) {
        return text.length() <= width ? text : text.substring(0, width - 2) + "..";
    }

    /** Splits text into lines no wider than width, breaking between words. "\n" starts a new line. */
    public static List<String> wrap(String text, int width) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n")) {
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.trim().split("\\s+")) {
                if (line.length() > 0 && line.length() + 1 + word.length() > width) {
                    lines.add(line.toString());
                    line.setLength(0);
                }
                if (line.length() > 0) {
                    line.append(' ');
                }
                line.append(word);
            }
            lines.add(line.toString());
        }
        return lines;
    }

    public static String line(char character, int width) {
        return String.valueOf(character).repeat(width);
    }
}
