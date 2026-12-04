package com.a;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class Employee_Dept {

    // HCL - GAP 11-10
    // Immutable data carrier for Employee
    public record Employee(String name, String department, BigDecimal salary) {}

    public static void main(String[] args) {
        List<Employee> employees = List.of(
                new Employee("Alice", "Engineering", new BigDecimal("145000.00")),
                new Employee("Bob", "Engineering", new BigDecimal("162000.00")),
                new Employee("Charlie", "Sales", new BigDecimal("95000.00")),
                new Employee("Diana", "Sales", new BigDecimal("118000.00")),
                new Employee("Evan", "HR", new BigDecimal("88000.00"))
        );

        // Group by department and find the employee with the highest salary
        Map<String, Optional<Employee>> highestPaidByDept = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::department,
                        Collectors.maxBy(Comparator.comparing(Employee::salary))
                ));

        // Output the results
        System.out.println("Maximum Salary per Department:");
        highestPaidByDept.forEach((department, employeeOpt) ->
                employeeOpt.ifPresent(emp ->
                        System.out.printf("%-12s : $%,.2f (%s)%n", department, emp.salary(), emp.name())
                )
        );
    }
}

