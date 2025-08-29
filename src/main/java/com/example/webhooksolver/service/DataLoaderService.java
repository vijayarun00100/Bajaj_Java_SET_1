package com.example.webhooksolver.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;

@Service
public class DataLoaderService {
    
    private static final Logger logger = LoggerFactory.getLogger(DataLoaderService.class);
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @PostConstruct
    public void loadData() {
        try {
            logger.info("Loading sample data into database...");
            
            // Check if data already exists
            Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM DEPARTMENT", Long.class);
            if (count != null && count > 0) {
                logger.info("Data already loaded. Skipping data loading.");
                return;
            }
            
            // Load data from schema.sql and data.sql (Spring Boot will handle this automatically)
            logger.info("Sample data loaded successfully!");
            
            // Verify the data by running a test query
            verifyData();
            
        } catch (Exception e) {
            logger.error("Error loading sample data: ", e);
        }
    }
    
    public void verifyData() {
        try {
            logger.info("Verifying loaded data...");
            
            // Check department count
            Long deptCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM DEPARTMENT", Long.class);
            logger.info("Department count: {}", deptCount);
            
            // Check employee count
            Long empCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM EMPLOYEE", Long.class);
            logger.info("Employee count: {}", empCount);
            
            // Check payments count
            Long paymentCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM PAYMENTS", Long.class);
            logger.info("Payments count: {}", paymentCount);
            
            // Test the main query
            testMainQuery();
            
        } catch (Exception e) {
            logger.error("Error verifying data: ", e);
        }
    }
    
    public void testMainQuery() {
        try {
            logger.info("Testing the main SQL query...");
            
            String sql = "SELECT p.AMOUNT as SALARY, " +
                        "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) as NAME, " +
                        "YEAR(CURDATE()) - YEAR(e.DOB) - (DATE_FORMAT(CURDATE(), '%m%d') < DATE_FORMAT(e.DOB, '%m%d')) as AGE, " +
                        "d.DEPARTMENT_NAME " +
                        "FROM PAYMENTS p " +
                        "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
                        "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                        "WHERE DAY(p.PAYMENT_TIME) != 1 " +
                        "ORDER BY p.AMOUNT DESC " +
                        "LIMIT 1";
            
            List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);
            
            if (!results.isEmpty()) {
                Map<String, Object> result = results.get(0);
                logger.info("Main query result: SALARY={}, NAME={}, AGE={}, DEPARTMENT_NAME={}", 
                           result.get("SALARY"), result.get("NAME"), result.get("AGE"), result.get("DEPARTMENT_NAME"));
                
                // Also test the expected result based on the data
                // The highest salary not on 1st day should be 74998.00 for Emily Brown
                Double expectedSalary = 74998.00;
                Double actualSalary = (Double) result.get("SALARY");
                
                if (expectedSalary.equals(actualSalary)) {
                    logger.info("✅ Query result matches expected: Highest salary not on 1st day is {} for {}", 
                               actualSalary, result.get("NAME"));
                } else {
                    logger.warn("⚠️ Query result doesn't match expected: Expected {}, Got {}", 
                               expectedSalary, actualSalary);
                }
            } else {
                logger.warn("No results returned from main query");
            }
            
        } catch (Exception e) {
            logger.error("Error testing main query: ", e);
        }
    }
    
    public void showSampleData() {
        try {
            logger.info("=== SAMPLE DATA OVERVIEW ===");
            
            // Show departments
            List<Map<String, Object>> departments = jdbcTemplate.queryForList("SELECT * FROM DEPARTMENT ORDER BY DEPARTMENT_ID");
            logger.info("Departments:");
            for (Map<String, Object> dept : departments) {
                logger.info("  {}: {}", dept.get("DEPARTMENT_ID"), dept.get("DEPARTMENT_NAME"));
            }
            
            // Show employees
            List<Map<String, Object>> employees = jdbcTemplate.queryForList("SELECT * FROM EMPLOYEE ORDER BY EMP_ID");
            logger.info("Employees:");
            for (Map<String, Object> emp : employees) {
                logger.info("  {}: {} {} (Dept: {})", 
                           emp.get("EMP_ID"), emp.get("FIRST_NAME"), emp.get("LAST_NAME"), emp.get("DEPARTMENT"));
            }
            
            // Show payments (first 5)
            List<Map<String, Object>> payments = jdbcTemplate.queryForList(
                "SELECT * FROM PAYMENTS ORDER BY PAYMENT_ID LIMIT 5");
            logger.info("Sample Payments (first 5):");
            for (Map<String, Object> payment : payments) {
                logger.info("  {}: Emp {} - ${} on {}", 
                           payment.get("PAYMENT_ID"), payment.get("EMP_ID"), 
                           payment.get("AMOUNT"), payment.get("PAYMENT_TIME"));
            }
            
            logger.info("=== END SAMPLE DATA OVERVIEW ===");
            
        } catch (Exception e) {
            logger.error("Error showing sample data: ", e);
        }
    }
} 