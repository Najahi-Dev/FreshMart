package com.freshmart.ui;

import com.freshmart.exception.ActionCancelledException;
import com.freshmart.exception.FreshMartException;
import com.freshmart.exception.InputClosedException;
import com.freshmart.util.TextUtil;
import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.UserInterruptException;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.AttributedString;
import org.jline.utils.AttributedStyle;
import org.jline.utils.InfoCmp.Capability;

import java.io.IOException;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Wraps the JLine terminal: printing, typed input, clearing the screen.
 *
 * If no real terminal is available (IDE console, piped input) JLine gives a
 * "dumb" terminal. Arrow keys cannot work there, so MenuSelector falls back
 * to number input. The "--simple" start-up option forces that mode.
 */
public class ConsoleIO implements AutoCloseable {

    /** The go back key, used in every menu and every typed field. */
    public static final String BACK_KEY = "#";

    private static final AttributedStyle ERROR_STYLE = AttributedStyle.DEFAULT.foreground(AttributedStyle.RED);
    private static final AttributedStyle SUCCESS_STYLE = AttributedStyle.DEFAULT.foreground(AttributedStyle.GREEN);
    private static final AttributedStyle NOTIFICATION_STYLE = AttributedStyle.DEFAULT.foreground(AttributedStyle.CYAN);

    private final Terminal terminal;
    private final LineReader lineReader;
    private final boolean arrowKeysSupported;
    private final boolean colourSupported;

    public ConsoleIO(boolean forceNumberMenus) throws IOException {
        Logger.getLogger("org.jline").setLevel(Level.OFF);   // hide JLine's "dumb terminal" warning
        this.terminal = TerminalBuilder.builder().system(true).dumb(true).build();
        this.lineReader = LineReaderBuilder.builder()
                .terminal(terminal)
                .option(LineReader.Option.DISABLE_EVENT_EXPANSION, true)   // treat "!" as normal text
                .build();
        boolean dumb = Terminal.TYPE_DUMB.equals(terminal.getType())
                || Terminal.TYPE_DUMB_COLOR.equals(terminal.getType());
        this.arrowKeysSupported = !forceNumberMenus && !dumb;
        this.colourSupported = !dumb;
    }

    public Terminal getTerminal() {
        return terminal;
    }

    public boolean isArrowKeysSupported() {
        return arrowKeysSupported;
    }

    public void clearScreen() {
        if (arrowKeysSupported) {
            terminal.puts(Capability.clear_screen);
        } else {
            terminal.writer().println();   // IDE consoles do not understand clear-screen codes
        }
        terminal.flush();
    }

    public void print(String text) {
        terminal.writer().print(text);
        terminal.flush();
    }

    public void println(String text) {
        terminal.writer().println(text);
        terminal.flush();
    }

    /** Clears the screen and draws the same title box the menus use, with a hint line under it. */
    public void printHeader(String title, String hint) {
        clearScreen();
        println(TextUtil.box(title, MenuSelector.BOX_WIDTH));
        println("  " + hint + "\n");
    }

    /**
     * Shows a failed action in a red panel:
     * +------------------------------------------------------------+
     * | ERROR - Order not placed                                   |
     * +------------------------------------------------------------+
     * | Reason: Fruits subtotal LKR 900.00 is below the minimum    |
     * |         order value of LKR 2,500.00 for Fruits.            |
     * +------------------------------------------------------------+
     */
    public void printError(String context, String reason) {
        printPanel("ERROR - " + context, "Reason: ", reason, ERROR_STYLE);
    }

    /** Shows a completed action in a green panel. */
    public void printSuccess(String message) {
        printPanel("SUCCESS", "", message, SUCCESS_STYLE);
    }

    /** Short red line for a wrong value inside a form; the field is then asked again. */
    public void printFieldError(String message) {
        println(colour("  [!] " + message, ERROR_STYLE));
    }

    /** Observer output: [NOTIFICATION] To: email. Order #id is now STATE. (in cyan) */
    public void printNotification(String message) {
        println(colour(message, NOTIFICATION_STYLE));
    }

    private void printPanel(String title, String label, String message, AttributedStyle style) {
        int inner = MenuSelector.BOX_WIDTH;
        int textWidth = inner - 2 - label.length();
        String border = colour("+" + TextUtil.line('-', inner) + "+", style);
        String side = colour("|", style);

        println("");
        println(border);
        println(side + colour(" " + pad(TextUtil.fit(title, inner - 2), inner - 1), style.bold()) + side);
        println(border);
        String indent = " ".repeat(label.length());
        boolean first = true;
        for (String line : TextUtil.wrap(message, textWidth)) {
            println(side + " " + pad((first ? label : indent) + line, inner - 1) + side);
            first = false;
        }
        println(border);
    }

    /** Adds colour codes in a real terminal; IDE consoles get plain text. */
    private String colour(String text, AttributedStyle style) {
        return colourSupported ? new AttributedString(text, style).toAnsi(terminal) : text;
    }

    private static String pad(String text, int width) {
        return String.format("%-" + width + "s", text);
    }

    /** Reads one line. Ctrl+C cancels the current action; end of input exits the app. */
    public String readLine(String prompt) {
        try {
            return lineReader.readLine(prompt);
        } catch (UserInterruptException e) {
            throw new ActionCancelledException();
        } catch (EndOfFileException e) {
            throw new InputClosedException();
        }
    }

    /** Reads a password with the characters hidden. Typing # goes back. */
    public String readPassword(String prompt) {
        try {
            return goBackIfRequested(lineReader.readLine(prompt, '*').trim());
        } catch (UserInterruptException e) {
            throw new ActionCancelledException();
        } catch (EndOfFileException e) {
            throw new InputClosedException();
        }
    }

    /**
     * Reads a required value and keeps asking until the parser accepts it.
     * Typing # goes back (cancels the whole action).
     */
    public <T> T readValid(String prompt, Function<String, T> parser) {
        while (true) {
            String raw = goBackIfRequested(readLine(prompt).trim());
            if (raw.isEmpty()) {
                printFieldError("This field is required. Type " + BACK_KEY + " to go back.");
                continue;
            }
            try {
                return parser.apply(raw);
            } catch (FreshMartException e) {
                printFieldError(e.getMessage());
            }
        }
    }

    /** Like readValid, but a blank entry keeps the current value (used by update forms). # still goes back. */
    public <T> T readOptional(String prompt, Function<String, T> parser, T currentValue) {
        while (true) {
            String raw = goBackIfRequested(readLine(prompt).trim());
            if (raw.isEmpty()) {
                return currentValue;
            }
            try {
                return parser.apply(raw);
            } catch (FreshMartException e) {
                printFieldError(e.getMessage());
            }
        }
    }

    private static String goBackIfRequested(String input) {
        if (BACK_KEY.equals(input)) {
            throw new ActionCancelledException();
        }
        return input;
    }

    public void pause() {
        readLine("\nPress ENTER to continue...");
    }

    @Override
    public void close() {
        try {
            terminal.close();
        } catch (IOException e) {
            System.err.println("Could not close the terminal: " + e.getMessage());
        }
    }
}
