import java.util.Stack;

/**
 * ExpressionEvaluator.java
 *
 * Demonstrates a classic and practical use of stacks:
 *   1. Infix  → Postfix  conversion  (Shunting-Yard algorithm)
 *   2. Postfix expression evaluation
 *   3. Balanced Parentheses checker
 *
 * Uses Java's built-in Stack<> internally so that this class
 * focuses on algorithm clarity rather than reimplementing the ADT.
 */
public class ExpressionEvaluator {

    // ─────────────────────────────────────────────
    // 1. Balanced Parentheses Checker
    // ─────────────────────────────────────────────

    /**
     * Checks whether the given expression has balanced brackets:
     *   '(', ')', '{', '}', '[', ']'
     *
     * @param expression string to check
     * @return true if all brackets are properly matched and closed
     */
    public static boolean isBalanced(String expression) {
        Stack<Character> stack = new Stack<>();

        for (char ch : expression.toCharArray()) {
            // Push every opening bracket
            if (ch == '(' || ch == '{' || ch == '[') {
                stack.push(ch);
            }
            // For every closing bracket, check the top of the stack
            else if (ch == ')' || ch == '}' || ch == ']') {
                if (stack.isEmpty()) return false;

                char open = stack.pop();
                if ((ch == ')' && open != '(') ||
                    (ch == '}' && open != '{') ||
                    (ch == ']' && open != '[')) {
                    return false;   // mismatched pair
                }
            }
        }
        // Stack must be empty for expression to be balanced
        return stack.isEmpty();
    }

    // ─────────────────────────────────────────────
    // 2. Infix → Postfix Conversion (Shunting-Yard)
    // ─────────────────────────────────────────────

    /**
     * Returns the precedence weight of an operator.
     * Higher value = evaluated first.
     */
    private static int precedence(char op) {
        switch (op) {
            case '+': case '-': return 1;
            case '*': case '/': return 2;
            case '^':           return 3;   // right-associative, handled separately
            default:            return -1;
        }
    }

    /** @return true if the character is a supported operator */
    private static boolean isOperator(char ch) {
        return ch == '+' || ch == '-' || ch == '*' || ch == '/' || ch == '^';
    }

    /**
     * Converts an infix expression (e.g. "3+5*2") to
     * postfix notation (e.g. "3 5 2 * +") using the Shunting-Yard algorithm.
     *
     * Rules:
     *   - Operands  → append directly to output
     *   - '('       → push to stack
     *   - ')'       → pop until '(' found
     *   - Operators → pop higher/equal precedence ops before pushing
     *
     * @param infix space-free infix expression with single-digit operands
     * @return postfix expression with space-separated tokens
     */
    public static String infixToPostfix(String infix) {
        Stack<Character> stack = new Stack<>();
        StringBuilder postfix = new StringBuilder();

        for (int i = 0; i < infix.length(); i++) {
            char ch = infix.charAt(i);

            if (ch == ' ') continue;  // skip spaces

            if (Character.isDigit(ch)) {
                // Operand: add to output (handle multi-digit numbers)
                postfix.append(ch);
                // Peek ahead to see if the next char is also a digit
                while (i + 1 < infix.length() && Character.isDigit(infix.charAt(i + 1))) {
                    postfix.append(infix.charAt(++i));
                }
                postfix.append(' ');

            } else if (ch == '(') {
                stack.push(ch);

            } else if (ch == ')') {
                // Pop until we find the matching '('
                while (!stack.isEmpty() && stack.peek() != '(') {
                    postfix.append(stack.pop()).append(' ');
                }
                if (!stack.isEmpty()) stack.pop();  // discard '('

            } else if (isOperator(ch)) {
                // Pop operators with higher or equal precedence (except '^' which is right-associative)
                while (!stack.isEmpty() && stack.peek() != '(' &&
                       isOperator(stack.peek()) &&
                       (ch == '^' ? precedence(stack.peek()) > precedence(ch)
                                  : precedence(stack.peek()) >= precedence(ch))) {
                    postfix.append(stack.pop()).append(' ');
                }
                stack.push(ch);
            }
        }

        // Pop remaining operators from the stack
        while (!stack.isEmpty()) {
            postfix.append(stack.pop()).append(' ');
        }

        return postfix.toString().trim();
    }

    // ─────────────────────────────────────────────
    // 3. Postfix Expression Evaluator
    // ─────────────────────────────────────────────

    /**
     * Evaluates a postfix (Reverse Polish Notation) expression.
     *
     * Algorithm:
     *   - Scan tokens left to right
     *   - If operand → push onto stack
     *   - If operator → pop two operands, apply operator, push result
     *
     * @param postfix space-separated postfix expression
     * @return the integer result of evaluating the expression
     * @throws ArithmeticException on division by zero
     * @throws IllegalArgumentException on malformed expressions
     */
    public static double evaluatePostfix(String postfix) {
        Stack<Double> stack = new Stack<>();
        String[] tokens = postfix.split("\\s+");

        for (String token : tokens) {
            if (token.isEmpty()) continue;

            // Try parsing as a number first
            try {
                stack.push(Double.parseDouble(token));
            } catch (NumberFormatException e) {
                // Must be an operator
                if (stack.size() < 2) {
                    throw new IllegalArgumentException(
                        "Malformed postfix expression: not enough operands for operator '" + token + "'");
                }
                double b = stack.pop();   // second operand (popped first)
                double a = stack.pop();   // first operand

                switch (token) {
                    case "+": stack.push(a + b); break;
                    case "-": stack.push(a - b); break;
                    case "*": stack.push(a * b); break;
                    case "/":
                        if (b == 0) throw new ArithmeticException("Division by zero!");
                        stack.push(a / b);
                        break;
                    case "^": stack.push(Math.pow(a, b)); break;
                    default:
                        throw new IllegalArgumentException("Unknown operator: " + token);
                }
            }
        }

        if (stack.size() != 1) {
            throw new IllegalArgumentException("Malformed postfix expression: too many operands.");
        }
        return stack.pop();
    }

    // ─────────────────────────────────────────────
    // Convenience: evaluate directly from infix
    // ─────────────────────────────────────────────

    /**
     * Converts an infix expression to postfix, then evaluates it.
     *
     * @param infix the infix expression string
     * @return the evaluated result
     */
    public static double evaluateInfix(String infix) {
        String postfix = infixToPostfix(infix);
        return evaluatePostfix(postfix);
    }
}
