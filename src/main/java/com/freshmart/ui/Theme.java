package com.freshmart.ui;

import com.freshmart.model.OrderStatus;
import com.freshmart.model.StockStatus;
import org.jline.terminal.Terminal;
import org.jline.utils.AttributedString;
import org.jline.utils.AttributedStyle;

/**
 * The one place that decides the CLI colours, so the whole app looks consistent.
 *
 *   Brand / borders  : green          Titles, selection bar: bright white
 *   Labels, headings : cyan           Hints, help : grey
 *   Success          : green          Errors      : red
 *   Warnings         : yellow         Notifications: bright blue
 *
 * Colours are switched on only for a real terminal (ConsoleIO calls enable()).
 * Until then every method returns the text unchanged, so IDE consoles, piped
 * input and unit tests get plain text.
 */
public final class Theme {

    private static final AttributedStyle BRAND = fg(AttributedStyle.GREEN);
    private static final AttributedStyle TITLE = fg(AttributedStyle.WHITE | AttributedStyle.BRIGHT).bold();
    private static final AttributedStyle ACCENT = fg(AttributedStyle.CYAN);
    private static final AttributedStyle HEADING = fg(AttributedStyle.CYAN).bold();
    private static final AttributedStyle MUTED = fg(AttributedStyle.BLACK | AttributedStyle.BRIGHT);
    private static final AttributedStyle SUCCESS = fg(AttributedStyle.GREEN);
    private static final AttributedStyle ERROR = fg(AttributedStyle.RED);
    private static final AttributedStyle WARNING = fg(AttributedStyle.YELLOW);
    private static final AttributedStyle NOTIFICATION = fg(AttributedStyle.BLUE | AttributedStyle.BRIGHT);
    private static final AttributedStyle SELECTED = AttributedStyle.DEFAULT
            .background(AttributedStyle.WHITE | AttributedStyle.BRIGHT).foreground(AttributedStyle.BLACK).bold();

    private static Terminal terminal;   // null = colours off

    private Theme() {
        // static helper, no instances
    }

    /** Turns colours on for this terminal. */
    static void enable(Terminal colourTerminal) {
        terminal = colourTerminal;
    }

    public static String brand(String text) {
        return paint(text, BRAND);
    }

    public static String brandBold(String text) {
        return paint(text, BRAND.bold());
    }

    public static String title(String text) {
        return paint(text, TITLE);
    }

    public static String accent(String text) {
        return paint(text, ACCENT);
    }

    public static String heading(String text) {
        return paint(text, HEADING);
    }

    public static String muted(String text) {
        return paint(text, MUTED);
    }

    public static String success(String text) {
        return paint(text, SUCCESS);
    }

    public static String successBold(String text) {
        return paint(text, SUCCESS.bold());
    }

    public static String error(String text) {
        return paint(text, ERROR);
    }

    public static String errorBold(String text) {
        return paint(text, ERROR.bold());
    }

    public static String warning(String text) {
        return paint(text, WARNING);
    }

    public static String notification(String text) {
        return paint(text, NOTIFICATION);
    }

    /** The highlight bar on the selected menu option. */
    public static String selected(String text) {
        return paint(text, SELECTED);
    }

    /** In Stock = green, Low Stock = yellow, Out of Stock = red. */
    public static String stockStatus(StockStatus status, String text) {
        return switch (status) {
            case IN_STOCK -> success(text);
            case LOW_STOCK -> warning(text);
            case OUT_OF_STOCK -> error(text);
        };
    }

    /** Placed = cyan, Out for Delivery = yellow, Delivered = green, Cancelled = red. */
    public static String orderStatus(OrderStatus status, String text) {
        return switch (status) {
            case PLACED -> accent(text);
            case OUT_FOR_DELIVERY -> warning(text);
            case DELIVERED -> success(text);
            case CANCELLED -> error(text);
        };
    }

    private static String paint(String text, AttributedStyle style) {
        return terminal == null ? text : new AttributedString(text, style).toAnsi(terminal);
    }

    private static AttributedStyle fg(int colour) {
        return AttributedStyle.DEFAULT.foreground(colour);
    }
}
