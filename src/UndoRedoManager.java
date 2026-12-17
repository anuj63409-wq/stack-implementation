import java.util.LinkedList;
import java.util.Deque;

/**
 * UndoRedoManager.java
 *
 * Demonstrates using two stacks to implement a classic Undo/Redo system.
 *
 * Design:
 *   - undoStack  : holds all committed actions (most recent on top)
 *   - redoStack  : holds actions that were undone (can be re-applied)
 *
 * When a new action is performed, the redo history is cleared
 * (matches behavior in Word, VS Code, Photoshop, etc.)
 */
public class UndoRedoManager {

    // Using Deque as a stack (ArrayDeque is faster than java.util.Stack)
    private final Deque<String> undoStack = new LinkedList<>();
    private final Deque<String> redoStack = new LinkedList<>();

    // ─────────────────────────────────────────────
    // Core Operations
    // ─────────────────────────────────────────────

    /**
     * Performs a new action and records it.
     * Clears the redo history because a new branch of history begins.
     *
     * @param action description of the action (e.g. "Typed 'Hello'")
     */
    public void performAction(String action) {
        undoStack.push(action);
        redoStack.clear();   // branching – future redo history is discarded
        System.out.println("[Action]  ➕  \"" + action + "\"");
    }

    /**
     * Undoes the most recent action.
     * Moves the action from the undo stack to the redo stack.
     */
    public void undo() {
        if (undoStack.isEmpty()) {
            System.out.println("[Undo]    ⚠️  Nothing to undo!");
            return;
        }
        String action = undoStack.pop();
        redoStack.push(action);
        System.out.println("[Undo]    ↩️  Undid: \"" + action + "\"");
    }

    /**
     * Re-applies the most recently undone action.
     * Moves the action from the redo stack back to the undo stack.
     */
    public void redo() {
        if (redoStack.isEmpty()) {
            System.out.println("[Redo]    ⚠️  Nothing to redo!");
            return;
        }
        String action = redoStack.pop();
        undoStack.push(action);
        System.out.println("[Redo]    ↪️  Redid: \"" + action + "\"");
    }

    // ─────────────────────────────────────────────
    // State Display
    // ─────────────────────────────────────────────

    /**
     * Prints the current state of both stacks side-by-side.
     */
    public void displayState() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║         Undo / Redo Manager State    ║");
        System.out.println("╠══════════════════════════════╦═══════╣");
        System.out.printf ("║  %-28s║%-7s║%n", "  UNDO STACK (top = latest)", " REDO  ");
        System.out.println("╠══════════════════════════════╩═══════╣");

        Object[] undos = undoStack.toArray();
        Object[] redos = redoStack.toArray();

        int maxRows = Math.max(undos.length, redos.length);
        if (maxRows == 0) {
            System.out.println("║  (both stacks empty)                 ║");
        } else {
            for (int i = 0; i < maxRows; i++) {
                String u = (i < undos.length) ? "↩ " + undos[i].toString() : "";
                String r = (i < redos.length) ? "↪ " + redos[i].toString() : "";
                System.out.printf("║  %-19s│ %-16s║%n", u, r);
            }
        }
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println("   Undo depth: " + undoStack.size() +
                           "  |  Redo depth: " + redoStack.size() + "\n");
    }

    // ─────────────────────────────────────────────
    // State Queries
    // ─────────────────────────────────────────────

    /** @return true if there is at least one action to undo */
    public boolean canUndo() { return !undoStack.isEmpty(); }

    /** @return true if there is at least one action to redo */
    public boolean canRedo() { return !redoStack.isEmpty(); }

    /** @return the most recent action without undoing it, or null if empty */
    public String peekLastAction() {
        return undoStack.isEmpty() ? null : undoStack.peek();
    }
}
