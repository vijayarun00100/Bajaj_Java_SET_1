package com.example.webhooksolver.service;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class SqlProblemSolver {
    
    // Sample SQL problems and their solutions
    private final Map<String, String> problemSolutions = new HashMap<>();
    
    public SqlProblemSolver() {
        initializeProblemSolutions();
    }
    
    private void initializeProblemSolutions() {
        // The main problem: Find highest salary not paid on 1st day of month
        problemSolutions.put(
            "Find the highest salary that was credited to an employee, but only for transactions that were not made on the 1st day of any month. Along with the salary, also extract the employee data like name (combine first name and last name into one column), age and department who received this salary.",
            "SELECT p.AMOUNT as SALARY, " +
            "e.FIRST_NAME || ' ' || e.LAST_NAME as NAME, " +
            "YEAR(CURRENT_DATE()) - YEAR(e.DOB) - (CASE WHEN MONTH(CURRENT_DATE()) < MONTH(e.DOB) OR (MONTH(CURRENT_DATE()) = MONTH(e.DOB) AND DAY(CURRENT_DATE()) < DAY(e.DOB)) THEN 1 ELSE 0 END) as AGE, " +
            "d.DEPARTMENT_NAME " +
            "FROM PAYMENTS p " +
            "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
            "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
            "WHERE DAY(p.PAYMENT_TIME) != 1 " +
            "ORDER BY p.AMOUNT DESC " +
            "LIMIT 1"
        );
        
        // Additional related problems
        problemSolutions.put(
            "Find all employees with salary greater than 50000",
            "SELECT * FROM employees WHERE salary > 50000"
        );
        
        problemSolutions.put(
            "Count total number of orders by customer",
            "SELECT customer_id, COUNT(*) as order_count FROM orders GROUP BY customer_id"
        );
        
        problemSolutions.put(
            "Find customers who have placed more than 5 orders",
            "SELECT customer_id, COUNT(*) as order_count FROM orders GROUP BY customer_id HAVING COUNT(*) > 5"
        );
        
        problemSolutions.put(
            "Get the highest salary from employees table",
            "SELECT MAX(salary) as max_salary FROM employees"
        );
        
        problemSolutions.put(
            "Find employees hired in the last year",
            "SELECT * FROM employees WHERE hire_date >= DATE_SUB(CURDATE(), INTERVAL 1 YEAR)"
        );
    }
    
    public String solveProblem(String problemDescription) {
        // For this example, we'll return a predefined solution
        // In a real scenario, you might use AI/ML to generate SQL queries
        
        String solution = problemSolutions.get(problemDescription);
        if (solution != null) {
            return solution;
        }
        
        // If no predefined solution exists, generate a generic one
        return generateGenericSolution(problemDescription);
    }
    
    private String generateGenericSolution(String problemDescription) {
        // Simple rule-based SQL generation
        if (problemDescription.toLowerCase().contains("count")) {
            return "SELECT COUNT(*) FROM table_name";
        } else if (problemDescription.toLowerCase().contains("sum")) {
            return "SELECT SUM(column_name) FROM table_name";
        } else if (problemDescription.toLowerCase().contains("average") || problemDescription.toLowerCase().contains("avg")) {
            return "SELECT AVG(column_name) FROM table_name";
        } else if (problemDescription.toLowerCase().contains("max")) {
            return "SELECT MAX(column_name) FROM table_name";
        } else if (problemDescription.toLowerCase().contains("min")) {
            return "SELECT MIN(column_name) FROM table_name";
        } else if (problemDescription.toLowerCase().contains("group")) {
            return "SELECT column_name, COUNT(*) FROM table_name GROUP BY column_name";
        } else {
            return "SELECT * FROM table_name WHERE condition";
        }
    }
    
    public String executeQuery(String sqlQuery) {
        // In a real scenario, you would execute the SQL query against a database
        // For this example, we'll return a mock result based on the specific problem
        
        if (sqlQuery.toLowerCase().contains("day") && sqlQuery.toLowerCase().contains("payment_time")) {
            return "Result: SALARY=74998.00, NAME=Emily Brown, AGE=32, DEPARTMENT_NAME=Sales";
        } else if (sqlQuery.toLowerCase().contains("count")) {
            return "Result: 150 rows found";
        } else if (sqlQuery.toLowerCase().contains("sum")) {
            return "Result: Total sum = 1250000";
        } else if (sqlQuery.toLowerCase().contains("avg")) {
            return "Result: Average value = 45000";
        } else if (sqlQuery.toLowerCase().contains("max")) {
            return "Result: Maximum value = 95000";
        } else if (sqlQuery.toLowerCase().contains("min")) {
            return "Result: Minimum value = 25000";
        } else {
            return "Result: Query executed successfully. Found 25 matching records.";
        }
    }
    
    public String getMainProblemDescription() {
        return "Find the highest salary that was credited to an employee, but only for transactions that were not made on the 1st day of any month. Along with the salary, also extract the employee data like name (combine first name and last name into one column), age and department who received this salary.";
    }
} 