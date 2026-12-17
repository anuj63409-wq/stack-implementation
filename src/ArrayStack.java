/**
 * ArrayStack.java
 * Stack implementation using a fixed-size array.
 * Supports: push, pop, peek, isEmpty, isFull, display, size
 */
public class ArrayStack {

    private int[] data;
    private int top;
    private int capacity;

    // ─────────────────────────────────────────────
    // Constructor
    // ─────────────────────────────────────────────

    /**
     * Creates an ArrayStack with the given maximum capacity.
     *
     * @param capacity maximum number of elements the stack can hold
     */
    public ArrayStack(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be a positive integer.");
        }
        this.capacity = capacity;
        this.data = new int[capacity];
        this.top = -1;  // -1 means the stack is empty
    }

    // ─────────────────────────────────────────────
    // Core Operations
    // ─────────────────────────────────────────────

    /**
     * Pushes an element onto the top of the stack.
     *
     * @param value the integer to push
     * @throws StackOverflowException if the stack is already full
     */
    public void push(int value) {
        if (isFull()) {
            throw new StackOverflowException(
                "Stack Overflow! Cannot push " + value + ". Stack is full (capacity = " + capacity + ")."
            );
        }
        data[++top] = value;
        System.out.println("[ArrayStack] Pushed: " + value + "  |  Stack size: " + size());
    }

    /**
     * Removes and returns the element at the top of the stack.
     *
     * @return the element that was on top
     * @throws StackUnderflowException if the stack is empty
     */
    public int pop() {
        if (isEmpty()) {
            throw new StackUnderflowException("Stack Underflow! Cannot pop from an empty stack.");
        }
        int value = data[top--];
        System.out.println("[ArrayStack] Popped: " + value + "  |  Stack size: " + size());
        return value;
    }

    /**
     * Returns the element at the top without removing it.
     *
     * @return the top element
     * @throws StackUnderflowException if the stack is empty
     */
    public int peek() {
        if (isEmpty()) {
            throw new StackUnderflowException("Stack Underflow! Cannot peek into an empty stack.");
        }
        return data[top];
    }

    // ─────────────────────────────────────────────
    // State Queries
    // ─────────────────────────────────────────────

    /** @return true if the stack has no elements */
    public boolean isEmpty() {
        return top == -1;
    }

    /** @return true if the stack has reached its maximum capacity */
    public boolean isFull() {
        return top == capacity - 1;
    }

    /** @return current number of elements in the stack */
    public int size() {
        return top + 1;
    }

    /** @return the maximum capacity of this stack */
    public int getCapacity() {
        return capacity;
    }

    // ─────────────────────────────────────────────
    // Display
    // ─────────────────────────────────────────────

    /**
     * Prints all elements from top to bottom with a visual border.
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("[ArrayStack] Stack is EMPTY.");
            return;
        }
        System.out.println("\n┌─── ArrayStack (top → bottom) ───┐");
        for (int i = top; i >= 0; i--) {
            String marker = (i == top) ? "  ← TOP" : "";
            System.out.printf("│  %-8d                      │%s%n", data[i], marker);
        }
        System.out.println("└─────────────────────────────────┘");
        System.out.printf("   Size: %d / %d%n%n", size(), capacity);
    }

    // ─────────────────────────────────────────────
    // Custom Exceptions (static inner classes)
    // ─────────────────────────────────────────────

    public static class StackOverflowException extends RuntimeException {
        public StackOverflowException(String msg) { super(msg); }
    }

    public static class StackUnderflowException extends RuntimeException {
        public StackUnderflowException(String msg) { super(msg); }
    }
}
