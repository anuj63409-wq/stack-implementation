/**
 * LinkedStack.java
 * Stack implementation using a singly linked list.
 * No fixed capacity – grows dynamically as elements are added.
 * Supports: push, pop, peek, isEmpty, display, size
 */
public class LinkedStack {

    // ─────────────────────────────────────────────
    // Inner Node class
    // ─────────────────────────────────────────────

    /**
     * A single node in the linked list that backs the stack.
     */
    private static class Node {
        int data;
        Node next;

        Node(int data) {
            this.data = data;
            this.next = null;
        }
    }

    // ─────────────────────────────────────────────
    // Fields
    // ─────────────────────────────────────────────

    private Node top;   // reference to the topmost node
    private int size;   // current number of elements

    // ─────────────────────────────────────────────
    // Constructor
    // ─────────────────────────────────────────────

    /** Creates an empty LinkedStack. */
    public LinkedStack() {
        top = null;
        size = 0;
    }

    // ─────────────────────────────────────────────
    // Core Operations
    // ─────────────────────────────────────────────

    /**
     * Pushes an element onto the top of the stack.
     * Time Complexity: O(1)
     *
     * @param value the integer to push
     */
    public void push(int value) {
        Node newNode = new Node(value);
        newNode.next = top;  // link new node → old top
        top = newNode;       // update top pointer
        size++;
        System.out.println("[LinkedStack] Pushed: " + value + "  |  Stack size: " + size);
    }

    /**
     * Removes and returns the element at the top of the stack.
     * Time Complexity: O(1)
     *
     * @return the element that was on top
     * @throws StackUnderflowException if the stack is empty
     */
    public int pop() {
        if (isEmpty()) {
            throw new StackUnderflowException("Stack Underflow! Cannot pop from an empty stack.");
        }
        int value = top.data;
        top = top.next;      // move top pointer down
        size--;
        System.out.println("[LinkedStack] Popped: " + value + "  |  Stack size: " + size);
        return value;
    }

    /**
     * Returns the element at the top without removing it.
     * Time Complexity: O(1)
     *
     * @return the top element
     * @throws StackUnderflowException if the stack is empty
     */
    public int peek() {
        if (isEmpty()) {
            throw new StackUnderflowException("Stack Underflow! Cannot peek into an empty stack.");
        }
        return top.data;
    }

    // ─────────────────────────────────────────────
    // State Queries
    // ─────────────────────────────────────────────

    /** @return true if the stack has no elements */
    public boolean isEmpty() {
        return top == null;
    }

    /** @return current number of elements in the stack */
    public int size() {
        return size;
    }

    // ─────────────────────────────────────────────
    // Display
    // ─────────────────────────────────────────────

    /**
     * Prints all elements from top to bottom following the linked list.
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("[LinkedStack] Stack is EMPTY.");
            return;
        }
        System.out.println("\n┌─── LinkedStack (top → bottom) ──┐");
        Node current = top;
        boolean first = true;
        while (current != null) {
            String marker = first ? "  ← TOP" : "";
            System.out.printf("│  %-8d                      │%s%n", current.data, marker);
            current = current.next;
            first = false;
        }
        System.out.println("└─────────────────────────────────┘");
        System.out.printf("   Size: %d (dynamic – no fixed limit)%n%n", size);
    }

    // ─────────────────────────────────────────────
    // Custom Exceptions
    // ─────────────────────────────────────────────

    public static class StackUnderflowException extends RuntimeException {
        public StackUnderflowException(String msg) { super(msg); }
    }
}
