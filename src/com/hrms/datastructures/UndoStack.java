package com.hrms.datastructures;

import com.hrms.models.Action;

public class UndoStack {
    // A simple node-based Stack implementation (Custom Data Structure)
    private static class Node {
        Action data;
        Node next;

        Node(Action data) {
            this.data = data;
        }
    }

    private Node top;

    public UndoStack() {
        this.top = null;
    }

    public void push(Action action) {
        Node newNode = new Node(action);
        newNode.next = top;
        top = newNode;
    }

    public Action pop() {
        if (isEmpty()) {
            return null;
        }
        Action action = top.data;
        top = top.next;
        return action;
    }

    public boolean isEmpty() {
        return top == null;
    }
}
