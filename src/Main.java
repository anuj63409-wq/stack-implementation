/**
 * ═══════════════════════════════════════════════════════════════════
 *   STACK IMPLEMENTATION – Mini Project
 *   Main.java  –  Driver / Demo
 * ═══════════════════════════════════════════════════════════════════
 *
 *  Demos covered:
 *    1. ArrayStack  – all operations (push / pop / peek / isFull / display)
 *    2. LinkedStack – all operations (dynamic, no fixed limit)
 *    3. ExpressionEvaluator
 *         a. Balanced parentheses check
 *         b. Infix → Postfix conversion
 *         c. Postfix evaluation
 *    4. UndoRedoManager – two-stack undo / redo pattern
 * ═══════════════════════════════════════════════════════════════════
 */
public class Main {

    // ─── ANSI colour codes for nicer console output ────────────────
    private static final String RESET  = "\u001B[0m";
    private static final String CYAN   = "\u001B[36m";
    private static final String GREEN  = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED    = "\u001B[31m";
    private static final String BOLD   = "\u001B[1m";

    public static void main(String[] args) {

        separator("STACK IMPLEMENTATION – Mini Project in Java");

        // ─────────────────────────────────────────────────────────────
        // DEMO 1 : ArrayStack
        // ─────────────────────────────────────────────────────────────
        section("DEMO 1 : Array-based Stack  (capacity = 5)");

        ArrayStack arrStack = new ArrayStack(5);

        // Push elements
        System.out.println(YELLOW + "── Pushing elements ──" + RESET);
        arrStack.push(10);
        arrStack.push(20);
        arrStack.push(30);
        arrStack.push(40);
        arrStack.push(50);

        // Display the stack
        arrStack.display();

        // isFull / isEmpty checks
        System.out.println("isFull()  → " + arrStack.isFull());   // true
        System.out.println("isEmpty() → " + arrStack.isEmpty());  // false

        // Peek
        System.out.println("peek()    → " + arrStack.peek());     // 50

        // Pop two elements
        System.out.println(YELLOW + "\n── Popping 2 elements ──" + RESET);
        arrStack.pop();
        arrStack.pop();
        arrStack.display();

        // Overflow demo
        System.out.println(YELLOW + "── Overflow attempt after refilling ──" + RESET);
        arrStack.push(60);
        arrStack.push(70);   // fills the stack back to capacity 5  (3 + 2 = 5)
        try {
            arrStack.push(99);   // 6th push → should throw overflow
        } catch (ArrayStack.StackOverflowException e) {
            System.out.println(RED + "[CAUGHT] " + e.getMessage() + RESET);
        }

        // Underflow demo – pop everything then try one more
        System.out.println(YELLOW + "\n── Underflow attempt ──" + RESET);
        ArrayStack smallStack = new ArrayStack(2);
        smallStack.push(1);
        smallStack.pop();
        try {
            smallStack.pop();   // empty – should throw underflow
        } catch (ArrayStack.StackUnderflowException e) {
            System.out.println(RED + "[CAUGHT] " + e.getMessage() + RESET);
        }

        // ─────────────────────────────────────────────────────────────
        // DEMO 2 : LinkedStack
        // ─────────────────────────────────────────────────────────────
        section("DEMO 2 : Linked-List-based Stack  (dynamic size)");

        LinkedStack linkStack = new LinkedStack();

        System.out.println(YELLOW + "── Pushing elements ──" + RESET);
        linkStack.push(100);
        linkStack.push(200);
        linkStack.push(300);
        linkStack.push(400);

        linkStack.display();

        System.out.println("peek()    → " + linkStack.peek());  // 400
        System.out.println("isEmpty() → " + linkStack.isEmpty());

        System.out.println(YELLOW + "\n── Popping elements ──" + RESET);
        linkStack.pop();
        linkStack.pop();
        linkStack.display();

        // ─────────────────────────────────────────────────────────────
        // DEMO 3 : Expression Evaluator
        // ─────────────────────────────────────────────────────────────
        section("DEMO 3 : Expression Evaluator (Stack applications)");

        // --- 3a. Balanced Parentheses ---
        System.out.println(YELLOW + "── Balanced Parentheses Checker ──" + RESET);
        String[] tests = {
            "((a+b) * [c-d])",    // balanced
            "{[()]}",             // balanced
            "((a+b)",             // not balanced – missing closing
            ")(a+b)(",            // not balanced – wrong order
            "{a + (b * [c + d])}" // balanced
        };
        for (String expr : tests) {
            boolean ok = ExpressionEvaluator.isBalanced(expr);
            String status = ok ? GREEN + "BALANCED  ✓" : RED + "UNBALANCED ✗";
            System.out.printf("   %-28s → %s%s%n", expr, status, RESET);
        }

        // --- 3b. Infix → Postfix ---
        System.out.println(YELLOW + "\n── Infix → Postfix Conversion ──" + RESET);
        String[][] infixExprs = {
            {"3+5*2",           "3 5 2 * +"},
            {"(3+5)*2",         "3 5 + 2 *"},
            {"10+3*5/(16-4)",   "10 3 5 * 16 4 - / +"},
            {"2^3^2",           "2 3 2 ^ ^"},   // right-associative
        };
        for (String[] pair : infixExprs) {
            String infix   = pair[0];
            String expected = pair[1];
            String result  = ExpressionEvaluator.infixToPostfix(infix);
            System.out.printf("   Infix   : %s%n", infix);
            System.out.printf("   Postfix : %s%s%s%n",
                GREEN, result, RESET);
            System.out.printf("   Expected: %s%n%n", expected);
        }

        // --- 3c. Postfix Evaluation ---
        System.out.println(YELLOW + "── Postfix Evaluation ──" + RESET);
        String[][] postfixExprs = {
            {"3 5 2 * +",           "13.0"},    // 3 + 5*2 = 13
            {"3 5 + 2 *",           "16.0"},    // (3+5)*2 = 16
            {"10 3 5 * 16 4 - / +", "11.25"},   // 10 + (3*5)/(16-4) = 11.25
        };
        for (String[] pair : postfixExprs) {
            double result = ExpressionEvaluator.evaluatePostfix(pair[0]);
            System.out.printf("   Postfix: %-30s = %s%.4f%s (expected %s)%n",
                pair[0], GREEN, result, RESET, pair[1]);
        }

        // --- 3d. Direct Infix evaluation ---
        System.out.println(YELLOW + "\n── Direct Infix Evaluation ──" + RESET);
        String[] infixOnly = { "3+5*2", "(3+5)*2", "100/4+3*5" };
        for (String expr : infixOnly) {
            double val = ExpressionEvaluator.evaluateInfix(expr);
            System.out.printf("   %s = %s%.4f%s%n", expr, GREEN, val, RESET);
        }

        // ─────────────────────────────────────────────────────────────
        // DEMO 4 : Undo / Redo Manager
        // ─────────────────────────────────────────────────────────────
        section("DEMO 4 : Undo / Redo Manager  (two-stack pattern)");

        UndoRedoManager editor = new UndoRedoManager();

        System.out.println(YELLOW + "── Performing actions ──" + RESET);
        editor.performAction("Typed 'Hello'");
        editor.performAction("Typed ' World'");
        editor.performAction("Bold selection");
        editor.performAction("Change font size to 14");
        editor.displayState();

        System.out.println(YELLOW + "── Undoing 2 actions ──" + RESET);
        editor.undo();
        editor.undo();
        editor.displayState();

        System.out.println(YELLOW + "── Redoing 1 action ──" + RESET);
        editor.redo();
        editor.displayState();

        System.out.println(YELLOW + "── New action clears redo stack ──" + RESET);
        editor.performAction("Italic selection");   // redo stack must be cleared
        editor.displayState();

        System.out.println(YELLOW + "── Attempt redo after new action ──" + RESET);
        editor.redo();  // nothing to redo

        // ─────────────────────────────────────────────────────────────
        // DEMO 5 : Database-backed Stack (optional)
        // ─────────────────────────────────────────────────────────────
        databaseStackDemo();

        // ─────────────────────────────────────────────────────────────
        // Summary
        // ─────────────────────────────────────────────────────────────
        separator("All Demos Completed Successfully ✓");
        System.out.println(BOLD + CYAN);
        System.out.println("  Classes created:");
        System.out.println("    • ArrayStack.java      – Array-based stack (fixed capacity)");
        System.out.println("    • LinkedStack.java     – Linked-list stack (dynamic)");
        System.out.println("    • ExpressionEvaluator.java  – Balanced brackets, Infix→Postfix, evaluation");
        System.out.println("    • UndoRedoManager.java – Two-stack undo/redo pattern");
        System.out.println("    • JdbcStack.java       – SQL-backed stack (MySQL / PostgreSQL)");
        System.out.println("    • Main.java            – Driver / Demo" + RESET);
        System.out.println();
    }

    private static void databaseStackDemo() {
        String url = System.getenv("STACK_DB_URL");
        if (url == null || url.trim().isEmpty()) {
            System.out.println("\n[JdbcStack] Demo skipped. Set STACK_DB_URL to a MySQL or PostgreSQL JDBC URL to enable it.");
            return;
        }

        section("DEMO 5 : SQL-backed Stack (JDBC)");
        try (JdbcStack stack = new JdbcStack(
                url, System.getenv("STACK_DB_USER"), System.getenv("STACK_DB_PASSWORD"))) {
            System.out.println("Stored stack size → " + stack.size());
            stack.push(999);
            System.out.println("After push(999), peek() → " + stack.peek());
            System.out.println("Popped → " + stack.pop());
            System.out.println("Stored stack size → " + stack.size());
        } catch (java.sql.SQLException e) {
            throw new IllegalStateException(
                "Could not run the JDBC stack demo. Check the database URL, credentials, and JDBC driver classpath.",
                e
            );
        }
    }

    // ─── Helper formatting methods ─────────────────────────────────

    private static void separator(String title) {
        System.out.println(BOLD + CYAN);
        System.out.println("═".repeat(65));
        System.out.println("  " + title);
        System.out.println("═".repeat(65));
        System.out.println(RESET);
    }

    private static void section(String title) {
        System.out.println(BOLD + GREEN);
        System.out.println("\n▶  " + title);
        System.out.println("─".repeat(55) + RESET);
    }
}
