package com.hrms.models;

public class Action {
    public enum ActionType {
        ADD, DELETE, UPDATE
    }

    private ActionType type;
    private Employee employee;
    private Employee previousState; // Only used for UPDATE

    public Action(ActionType type, Employee employee) {
        this.type = type;
        this.employee = employee;
    }

    public Action(ActionType type, Employee employee, Employee previousState) {
        this.type = type;
        this.employee = employee;
        this.previousState = previousState;
    }

    public ActionType getType() { return type; }
    public Employee getEmployee() { return employee; }
    public Employee getPreviousState() { return previousState; }
}
