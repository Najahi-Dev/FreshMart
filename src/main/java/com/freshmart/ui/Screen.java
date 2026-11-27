package com.freshmart.ui;

import com.freshmart.exception.ActionCancelledException;
import com.freshmart.exception.FreshMartException;
import com.freshmart.exception.InputClosedException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Abstract parent of every screen. It holds the shared console and menu, and
 * the error handling that makes sure bad input never crashes the app.
 */
public abstract class Screen {

    /** How an action ended. */
    protected enum ActionResult { DONE, FAILED, CANCELLED }

    protected final ConsoleIO io;
    protected final MenuSelector menu;

    protected Screen(ConsoleIO io, MenuSelector menu) {
        this.io = io;
        this.menu = menu;
    }

    /**
     * Shows a menu again and again until the user picks the exit option.
     * The title and body are rebuilt each time, so they always show current data.
     */
    protected void menuLoop(Supplier<String> title, Supplier<String> body, List<MenuOption> options, String exitLabel) {
        List<String> labels = new ArrayList<>();
        options.forEach(option -> labels.add(option.label()));
        labels.add(exitLabel);
        while (true) {
            int choice = menu.select(title.get(), body.get(), labels);
            if (choice == options.size()) {
                return;
            }
            MenuOption option = options.get(choice);
            io.clearScreen();
            ActionResult result = runAction(option.errorContext(), option.action());
            if (result == ActionResult.FAILED || (result == ActionResult.DONE && option.pauseAfter())) {
                io.pause();   // let the user read the result or the error
            }
        }
    }

    /**
     * Runs one action. Business errors are shown as [ERROR] lines, a blank entry
     * or "Back" cancels quietly, and any unexpected error is reported, not thrown.
     */
    protected ActionResult runAction(String errorContext, Runnable action) {
        try {
            action.run();
            return ActionResult.DONE;
        } catch (ActionCancelledException e) {
            return ActionResult.CANCELLED;
        } catch (InputClosedException e) {
            throw e;                                    // let the app exit cleanly
        } catch (FreshMartException e) {
            io.printError(errorContext, e.getMessage());
        } catch (RuntimeException e) {
            io.printError(errorContext, "Unexpected problem: " + e.getMessage());
        }
        return ActionResult.FAILED;
    }

    /** Same as runAction, but returns the action's result if it succeeded. Pauses after an error. */
    protected <T> Optional<T> runForResult(String errorContext, Supplier<T> action) {
        AtomicReference<T> result = new AtomicReference<>();
        ActionResult outcome = runAction(errorContext, () -> result.set(action.get()));
        if (outcome == ActionResult.FAILED) {
            io.pause();
        }
        return Optional.ofNullable(result.get());
    }

    /** Yes / No menu. */
    protected boolean confirm(String question, String body) {
        return menu.select(question, body, List.of("Yes", "No")) == 0;
    }
}
