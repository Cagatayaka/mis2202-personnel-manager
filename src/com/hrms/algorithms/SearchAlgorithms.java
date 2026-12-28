package com.hrms.algorithms;

import com.hrms.models.Employee;
import java.util.ArrayList;
import java.util.List;

public class SearchAlgorithms {

    public static List<Employee> linearSearchByName(List<Employee> list, String nameQuery) {
        List<Employee> result = new ArrayList<>();
        String lowerQuery = nameQuery.toLowerCase();
        for (Employee emp : list) {
            if (emp.getName().toLowerCase().contains(lowerQuery)) {
                result.add(emp);
            }
        }
        return result;
    }

    public static Employee binarySearchByNameExact(List<Employee> sortedList, String targetName) {
        int left = 0;
        int right = sortedList.size() - 1;

        while (left <= right) {
            int mid = left + (right - left) / 2;
            Employee midEmp = sortedList.get(mid);

            int cmp = midEmp.getName().compareToIgnoreCase(targetName);

            if (cmp == 0) {
                return midEmp;
            } else if (cmp < 0) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }

        return null;
    }
}
