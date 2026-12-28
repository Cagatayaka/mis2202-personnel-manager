package com.hrms.models;

import java.io.Serializable;

public class Employee implements Serializable {
    private String id;
    private String name;
    private String department;
    private String role;
    private double salary;

    public Employee(String id, String name, String department, String role, double salary) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.role = role;
        this.salary = salary;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    @Override
    public String toString() {
        return id + "," + name + "," + department + "," + role + "," + salary;
    }

    // Creating an employee object from a comma-separated string
    public static Employee fromString(String data) {
        String[] parts = data.split(",");
        if (parts.length == 5) {
            return new Employee(parts[0], parts[1], parts[2], parts[3], Double.parseDouble(parts[4]));
        }
        return null;
    }
}
