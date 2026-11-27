package com.freshmart.ui;

import com.freshmart.exception.ActionCancelledException;
import com.freshmart.exception.FreshMartException;
import com.freshmart.exception.InputClosedException;
import com.freshmart.model.OrderStatus;
import com.freshmart.util.TextUtil;
import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.UserInterruptException;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.InfoCmp.Capability;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Wraps the JLine terminal: printing, typed input, clearing the screen, and the
 * shared look of every screen (title box, status line, message panels).
 *
 * If no real terminal is available (IDE console, piped input) JLine gives a
 * "dumb" terminal. Arrow keys and colours cannot work there, so MenuSelector
 * falls back to number input and Theme stays plain. "--simple" forces number menus.
 */
public class ConsoleIO implements AutoCloseable {

    /** The go back key, used in every menu and every typed field. */
    public static final String BACK_KEY = "#";
    public static final int BOX_WIDTH = 64;

    private static final DateTimeFormatter STATUS_DATE = DateTimeFormatter.ofPattern("EEE dd MMM yyyy");

    private final Terminal terminal;
    private final LineReader lineReader;
    private final boolean arrowKeysSupported;
    // Who is signed in, shown under every title box. Null when nobody is signed in.
    private Supplier<String> session;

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
        if (!dumb) {
            Theme.enable(terminal);
        }
    }

    public Terminal getTerminal() {
        return terminal;
    }

    public boolean isArrowKeysSupported() {
        return arrowKeysSupported;
    }

    /** Sets the "Signed in as ..." text for the status line (a Supplier, so name changes show at once). */
    public void setSession(Supplier<String> session) {
        this.session = session;
    }

    public void clearSession() {
        this.session = null;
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

    /**
     * The title box used by every menu and form, followed by the status line:
     * +----------------------------------------------------------------+
     * | Customer Menu - Nimal Perera                                   |
     * +----------------------------------------------------------------+
     *   Signed in: Nimal Perera (Customer)              Fri 27 Nov 2026
     */
    public String titleBox(String title) {
        int inner = Math.max(BOX_WIDTH, title.length() + 2);
        String border = Theme.brand("+" + TextUtil.line('-', inner) + "+");
        String side = Theme.brand("|");
        String left = session == null ? "Not signed in" : "Signed in: " + session.get();
        String right = LocalDate.now().format(STATUS_DATE);
        String status = "  " + pad(left, inner - right.length()) + right;
        return border + "\n"
                + side + " " + Theme.title(pad(title, inner - 1)) + side + "\n"
                + border + "\n"
                + Theme.muted(status);
    }

    /** Clears the screen and draws the title box with a hint line under it (used by forms). */
    public void printHeader(String title, String hint) {
        clearScreen();
        println(titleBox(title));
        println("");
        println("  " + Theme.muted(hint) + "\n");
    }

    /** Section heading inside a screen, for example a category name above a table. */
    public void printSection(String heading) {
        println("  " + Theme.heading(heading));
    }

    /**
     * Shows a failed action in a red panel:
     * +----------------------------------------------------------------+
     * | X  ERROR - Order not placed                                    |
     * +----------------------------------------------------------------+
     * | Reason: Fruits subtotal LKR 900.00 is below the minimum        |
     * |         order value of LKR 2,500.00 for Fruits.                |
     * +----------------------------------------------------------------+
     */
    public void printError(String context, String reason) {
        printPanel("X  ERROR - " + context, "Reason: ", reason, true);
    }

    /** Shows a completed action in a green panel. */
    public void printSuccess(String message) {
        printPanel("OK  SUCCESS", "", message, false);
    }

    /** Short red line for a wrong value inside a form; the field is then asked again. */
    public void printFieldError(String message) {
        println(Theme.error("  [!] " + message));
    }

    /** Observer output: [NOTIFICATION] To: email. Order #id is now STATE. */
    public void printNotification(String message) {
        println(Theme.notification(message));
    }

    /**
     * Prints the boxed invoice from InvoiceService with colours added:
     * green borders, bold brand line, cyan section headings, grey detail lines,
     * the order status in its status colour and the total in bold green.
     */
    public void printInvoice(String invoice, OrderStatus status) {
        println("");
        for (String line : invoice.split("\n")) {
            if (line.startsWith("+")) {
                println("  " + Theme.brand(line));
            } else if (line.length() >= 2 && line.startsWith("|") && line.endsWith("|")) {
                String inner = line.substring(1, line.length() - 1);
                println("  " + Theme.brand("|") + styleInvoiceContent(inner, status) + Theme.brand("|"));
            } else {
                println("  " + line);
            }
        }
    }

    private static String styleInvoiceContent(String inner, OrderStatus status) {
        String text = inner.trim();
        if (text.isEmpty()) {
            return inner;
        }
        if (text.startsWith("FreshMart Grocery Delivery")) {
            return Theme.title(inner);
        }
        if (text.startsWith("TOTAL PAYABLE")) {
            return Theme.successBold(inner);
        }
        if (text.startsWith("BILL TO") || text.startsWith("BILL SUMMARY") || text.startsWith("ID ")) {
            return Theme.heading(inner);
        }
        if (text.chars().allMatch(ch -> ch == '-' || ch == '=') || text.startsWith("- ")) {
            return Theme.muted(inner);          // rules and per-category detail lines
        }
        if (text.startsWith("Thank you")) {
            return Theme.brandBold(inner);
        }
        String statusText = "Status     : " + status.getDisplayName();
        if (inner.contains(statusText)) {
            return inner.replace(statusText,
                    "Status     : " + Theme.orderStatus(status, status.getDisplayName()));
        }
        return inner;
    }

    private void printPanel(String title, String label, String message, boolean isError) {
        int inner = BOX_WIDTH;
        Function<String, String> paint = isError ? Theme::error : Theme::success;
        Function<String, String> paintBold = isError ? Theme::errorBold : Theme::successBold;
        String border = paint.apply("+" + TextUtil.line('-', inner) + "+");
        String side = paint.apply("|");

        println("");
        println(border);
        println(side + " " + paintBold.apply(pad(TextUtil.fit(title, inner - 2), inner - 1)) + side);
        println(border);
        String indent = " ".repeat(label.length());
        boolean first = true;
        for (String line : TextUtil.wrap(message, inner - 2 - label.length())) {
            println(side + " " + pad((first ? label : indent) + line, inner - 1) + side);
            first = false;
        }
        println(border);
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
            return goBackIfRequested(lineReader.readLine(fieldPrompt(prompt), '*').trim());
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
            String raw = goBackIfRequested(readLine(fieldPrompt(prompt)).trim());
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
            String raw = goBackIfRequested(readLine(fieldPrompt(prompt)).trim());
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

    /** Field labels are indented and shown in the accent colour. */
    private static String fieldPrompt(String prompt) {
        return "  " + Theme.accent(prompt);
    }

    private static String goBackIfRequested(String input) {
        if (BACK_KEY.equals(input)) {
            throw new ActionCancelledException();
        }
        return input;
    }

    public void pause() {
        readLine("\n  " + Theme.muted("Press ENTER to continue..."));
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
