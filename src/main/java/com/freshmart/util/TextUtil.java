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

    /** Centres text inside the given width. */
    public static String center(String text, int width) {
        int padding = Math.max(0, (width - text.length()) / 2);
        return " ".repeat(padding) + text;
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

    /**
     * Draws a title box, at least minWidth wide:
     * +--------------------------+
     * | Customer Menu - Nimal    |
     * +--------------------------+
     */
    public static String box(String title, int minWidth) {
        int inner = Math.max(minWidth, title.length() + 2);
        String border = "+" + line('-', inner) + "+";
        return border + "\n| " + String.format("%-" + (inner - 1) + "s", title) + "|\n" + border;
    }
}
