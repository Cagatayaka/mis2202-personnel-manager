package com.hrms.datastructures;

import com.hrms.models.Employee;

public class PrintQueue {
    // Custom Queue implementation using Linked List
    private static class Node {
        Employee data;
        Node next;

        Node(Employee data) {
            this.data = data;
        }
    }

    private Node front;
    private Node rear;

    public PrintQueue() {
        this.front = null;
        this.rear = null;
    }

    public void enqueue(Employee employee) {
        Node newNode = new Node(employee);
        if (rear == null) {
            front = rear = newNode;
            return;
        }
        rear.next = newNode;
        rear = newNode;
    }

    public Employee dequeue() {
        if (front == null) {
            return null;
        }
        Employee employee = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        return employee;
    }

    public boolean isEmpty() {
        return front == null;
    }
}
