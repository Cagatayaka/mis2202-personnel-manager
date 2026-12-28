package com.hrms.datastructures;

import com.hrms.models.Employee;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataManager {
    // Singleton instance
    private static DataManager instance;

    // Hash map for fast O(1) lookups by ID
    private Map<String, Employee> employees;

    // Private constructor for Singleton
    private DataManager() {
        this.employees = new HashMap<>();
    }

    // Get the single instance of DataManager
    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    public void addEmployee(Employee emp) {
        employees.put(emp.getId(), emp);
    }

    public void removeEmployee(String id) {
        employees.remove(id);
    }

    public Employee getEmployee(String id) {
        return employees.get(id);
    }

    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employees.values());
    }

    public boolean exists(String id) {
        return employees.containsKey(id);
    }

    public void clear() {
        employees.clear();
    }
}
