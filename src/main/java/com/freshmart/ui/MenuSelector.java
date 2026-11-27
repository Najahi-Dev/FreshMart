package com.freshmart.ui;

import com.freshmart.exception.InputClosedException;
import com.freshmart.exception.ValidationException;
import com.freshmart.util.InputValidator;
import com.freshmart.util.TextUtil;
import org.jline.keymap.BindingReader;
import org.jline.keymap.KeyMap;
import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.utils.AttributedString;
import org.jline.utils.AttributedStyle;
import org.jline.utils.InfoCmp.Capability;

import java.util.List;

/**
 * Reusable menu: takes a title and options and returns the chosen index.
 *
 * +----------------------------------------------------------+
 * | Customer Menu - Nimal Perera                             |
 * +----------------------------------------------------------+
 *  >  1. Browse products by category     (highlighted)
 *     2. Search products
 *   Hint: UP/DOWN arrows to move, ENTER to select, # to go back.
 *
 * Arrow mode: UP / DOWN move the highlight, ENTER selects, and the number keys 1-9 jump straight to an option.
 * Number mode (fallback for IDE consoles): the user types the option number.
 *
 * Go back: pressing # (arrow mode) or typing # (number mode) chooses the LAST option.
 * Every menu therefore puts its Back / Logout / Cancel / No option last.
 */
public class MenuSelector {

    public static final int BOX_WIDTH = 60;

    private static final String ARROW_HINT =
            "Hint: UP/DOWN arrows to move, ENTER to select, " + ConsoleIO.BACK_KEY + " to go back.";
    private static final String NUMBER_HINT =
            "Hint: type the option number and press ENTER (" + ConsoleIO.BACK_KEY + " = go back).";
    private static final String UP = "up";
    private static final String DOWN = "down";
    private static final String ENTER = "enter";
    private static final String BACK = "back";

    private final ConsoleIO io;

    public MenuSelector(ConsoleIO io) {
        this.io = io;
    }

    public int select(String title, List<String> options) {
        return select(title, "", options);
    }

    /**
     * @param body optional text shown under the title box (for example a cart or a table),
     *             because the screen is cleared every time the menu redraws
     */
    public int select(String title, String body, List<String> options) {
        if (options.isEmpty()) {
            throw new IllegalArgumentException("A menu needs at least one option.");
        }
        return io.isArrowKeysSupported()
                ? selectWithArrows(title, body, options)
                : selectWithNumbers(title, body, options);
    }

    private int selectWithArrows(String title, String body, List<String> options) {
        Terminal terminal = io.getTerminal();
        KeyMap<String> keyMap = new KeyMap<>();
        bind(keyMap, UP, KeyMap.key(terminal, Capability.key_up), "\033[A", "\033OA");
        bind(keyMap, DOWN, KeyMap.key(terminal, Capability.key_down), "\033[B", "\033OB");
        bind(keyMap, ENTER, "\r", "\n");
        bind(keyMap, BACK, ConsoleIO.BACK_KEY);
        for (int number = 1; number <= Math.min(9, options.size()); number++) {
            keyMap.bind(String.valueOf(number), String.valueOf(number));   // number keys select directly
        }
        BindingReader bindingReader = new BindingReader(terminal.reader());

        Attributes savedAttributes = terminal.enterRawMode();
        try {
            int selected = 0;
            while (true) {
                draw(title, body, options, selected, true);
                String key = bindingReader.readBinding(keyMap);
                if (key == null) {
                    throw new InputClosedException();
                }
                switch (key) {
                    case UP -> selected = (selected - 1 + options.size()) % options.size();
                    case DOWN -> selected = (selected + 1) % options.size();
                    case ENTER -> {
                        return selected;
                    }
                    case BACK -> {
                        return options.size() - 1;
                    }
                    default -> {
                        return Integer.parseInt(key) - 1;
                    }
                }
            }
        } finally {
            terminal.setAttributes(savedAttributes);
        }
    }

    private int selectWithNumbers(String title, String body, List<String> options) {
        draw(title, body, options, -1, false);
        while (true) {
            String raw = io.readLine("  Enter choice (1-" + options.size() + "): ").trim();
            if (ConsoleIO.BACK_KEY.equals(raw)) {
                return options.size() - 1;          // go back
            }
            try {
                int choice = InputValidator.parseWholeNumber(raw, "Choice");
                if (choice >= 1 && choice <= options.size()) {
                    return choice - 1;
                }
                io.printFieldError("Enter a number from 1 to " + options.size() + ", or " + ConsoleIO.BACK_KEY + " to go back.");
            } catch (ValidationException e) {
                io.printFieldError(e.getMessage());
            }
        }
    }

    private void draw(String title, String body, List<String> options, int selected, boolean arrowMode) {
        StringBuilder screen = new StringBuilder();
        screen.append(TextUtil.box(title, BOX_WIDTH)).append('\n');
        if (!body.isEmpty()) {
            screen.append(body).append("\n\n");
        }
        for (int i = 0; i < options.size(); i++) {
            String label = (i + 1) + ". " + options.get(i);
            if (i == selected) {
                screen.append(" >  ").append(highlight(label));
            } else {
                screen.append("    ").append(label);
            }
            screen.append('\n');
        }
        screen.append("  ").append(arrowMode ? ARROW_HINT : NUMBER_HINT).append('\n');

        io.clearScreen();
        // In raw mode some terminals do not turn "\n" into a new line plus carriage return, so send both.
        io.print(arrowMode ? screen.toString().replace("\n", "\r\n") : screen.toString());
    }

    /** Shows the selected option in reverse colours, like a highlighted bar. */
    private String highlight(String label) {
        return new AttributedString(label, AttributedStyle.INVERSE).toAnsi(io.getTerminal());
    }

    private static void bind(KeyMap<String> keyMap, String value, String... sequences) {
        for (String sequence : sequences) {
            if (sequence != null) {
                keyMap.bind(value, sequence);
            }
        }
    }
}
