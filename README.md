# Webhook Solver - Spring Boot Application

A Spring Boot application that demonstrates a complete workflow for webhook generation, SQL problem solving, and solution submission.

## Overview

This application implements the following workflow:

1. **On Startup**: Sends a POST request to generate a webhook
2. **Problem Solving**: Solves a specific SQL problem about employee salaries and stores the result
3. **Solution Submission**: Sends the final SQL query to the returned webhook URL using JWT authentication

## SQL Problem Statement

The application solves this specific problem:

**Find the highest salary that was credited to an employee, but only for transactions that were not made on the 1st day of any month. Along with the salary, also extract the employee data like name (combine first name and last name into one column), age and department who received this salary.**

### Sample Data

The application includes three tables with sample data:

1. **DEPARTMENT**: 6 departments (HR, Finance, Engineering, Sales, Marketing, IT)
2. **EMPLOYEE**: 10 employees with personal details and department assignments
3. **PAYMENTS**: 16 payment records with salary amounts and timestamps

### Expected Solution

The SQL query should return:
- **SALARY**: 74998.00 (highest salary not on 1st day)
- **NAME**: Emily Brown (employee who received this salary)
- **AGE**: 32 (calculated age)
- **DEPARTMENT_NAME**: Sales (department name)

## Features

- **Webhook Generation**: Automatically generates webhook on application startup
- **SQL Problem Solver**: Solves the specific salary analysis problem
- **Sample Data Loading**: Automatically populates H2 database with test data
- **Data Persistence**: Stores problems and solutions using JPA/H2 database
- **JWT Authentication**: Uses access tokens for secure webhook submission
- **Comprehensive Logging**: Detailed logging for debugging and monitoring
- **REST API**: Endpoints for testing and verification
- **Data Verification**: Automatic testing of the SQL query with sample data

## Technology Stack

- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database** (in-memory)
- **JWT Support** (jjwt library)
- **Maven** for dependency management
- **Java 17**

## Project Structure

```
src/main/java/com/example/webhooksolver/
├── WebhookSolverApplication.java    # Main application class
├── config/
│   └── AppConfig.java              # Configuration beans
├── controller/
│   └── SqlController.java          # REST API endpoints
├── dto/
│   ├── WebhookRequest.java         # Webhook generation request DTO
│   ├── WebhookResponse.java        # Webhook generation response DTO
│   └── SolutionRequest.java        # Solution submission DTO
├── entity/
│   └── SqlProblem.java             # JPA entity for SQL problems
├── repository/
│   └── SqlProblemRepository.java   # Data access layer
└── service/
    ├── WebhookService.java         # Main workflow orchestration
    ├── SqlProblemSolver.java       # SQL problem solving logic
    └── DataLoaderService.java      # Sample data loading and verification
```

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Setup and Running

### 1. Clone and Navigate
```bash
cd webhook-solver
```

### 2. Build the Project
```bash
mvn clean compile
```

### 3. Run the Application
```bash
mvn spring-boot:run
```

The application will start on port 8080.

### 4. Access H2 Console (Optional)
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: `password`

## API Endpoints

### 1. View Problem and Solution
```bash
GET /api/sql/problem
```
Returns the problem description and generated SQL solution.

### 2. Test Main Query
```bash
GET /api/sql/test
```
Executes the main SQL query against the sample data and shows results in logs.

### 3. View Sample Data
```bash
GET /api/sql/data
```
Displays overview of loaded sample data in logs.

### 4. Execute Custom Query
```bash
POST /api/sql/execute
Content-Type: application/json

{
    "query": "SELECT * FROM EMPLOYEE LIMIT 5"
}
```

## How It Works

### 1. Application Startup
When the application starts:
- Sample data is automatically loaded into H2 database
- Data verification is performed
- The main workflow is executed

### 2. Webhook Generation
- Sends POST request to: `https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA`
- Request payload:
```json
{
    "name": "John Doe",
    "regNo": "REG12347",
    "email": "john@example.com"
}
```

### 3. Response Processing
Receives response containing:
- `webhook`: URL to submit the solution
- `accessToken`: JWT token for authentication

### 4. SQL Problem Solving
- Generates SQL query for the salary analysis problem
- The query joins PAYMENTS, EMPLOYEE, and DEPARTMENT tables
- Filters out payments made on 1st day of month
- Orders by salary amount descending and limits to 1 result
- Calculates employee age dynamically

### 5. Solution Submission
- Submits solution to the webhook URL
- Uses JWT token in Authorization header
- Updates problem status based on submission result

## SQL Query Details

The generated SQL query:

```sql
SELECT p.AMOUNT as SALARY, 
       CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) as NAME, 
       YEAR(CURDATE()) - YEAR(e.DOB) - (DATE_FORMAT(CURDATE(), '%m%d') < DATE_FORMAT(e.DOB, '%m%d')) as AGE, 
       d.DEPARTMENT_NAME 
FROM PAYMENTS p 
JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID 
JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID 
WHERE DAY(p.PAYMENT_TIME) != 1 
ORDER BY p.AMOUNT DESC 
LIMIT 1
```

**Key Features:**
- **JOINs**: Combines payment, employee, and department information
- **Date Filtering**: `DAY(p.PAYMENT_TIME) != 1` excludes 1st day payments
- **String Concatenation**: `CONCAT()` combines first and last names
- **Age Calculation**: Dynamic age calculation based on current date
- **Ordering**: `ORDER BY p.AMOUNT DESC` finds highest salary
- **Limiting**: `LIMIT 1` returns only the top result

## Configuration

Key configuration properties in `application.properties`:

```properties
# SQL Initialization
spring.sql.init.mode=always
spring.sql.init.schema-locations=classpath:schema.sql
spring.sql.init.data-locations=classpath:data.sql
spring.jpa.defer-datasource-initialization=true

# Webhook generation URL
app.webhook.generation.url=https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA

# Request details
app.webhook.request.name=John Doe
app.webhook.request.regNo=REG12347
app.webhook.request.email=john@example.com

# Database and logging settings
spring.jpa.show-sql=true
logging.level.com.example.webhooksolver=DEBUG
```

## Testing

### Unit Tests
```bash
mvn test
```

### Integration Tests
```bash
mvn verify
```

### Manual Testing
1. Start the application
2. Check logs for data loading and verification
3. Use API endpoints to test functionality
4. Access H2 console to inspect database

## Expected Output

When the application runs successfully, you should see in the logs:

```
✅ Query result matches expected: Highest salary not on 1st day is 74998.0 for Emily Brown
```

This confirms that:
- Sample data is loaded correctly
- SQL query executes successfully
- Result matches the expected output (74998.00 for Emily Brown from Sales department)

## Troubleshooting

### Common Issues

1. **Port Already in Use**
   - Change `server.port` in `application.properties`
   - Or kill the process using the port

2. **Database Connection Issues**
   - Verify H2 database configuration
   - Check if another application is using the same database

3. **Webhook Generation Failures**
   - Verify network connectivity
   - Check if the webhook service is accessible
   - Review request payload format

4. **SQL Query Issues**
   - Check H2 console for data loading
   - Verify table structure and relationships
   - Review SQL syntax compatibility

### Debug Mode
Enable debug logging by setting:
```properties
logging.level.com.example.webhooksolver=DEBUG
logging.level.org.springframework.jdbc=DEBUG
```

## Future Enhancements

- **Real Database Integration**: Replace H2 with PostgreSQL/MySQL
- **AI-Powered SQL Generation**: Integrate with AI services for better SQL generation
- **Web Interface**: Add REST API endpoints and web UI
- **Scheduling**: Add support for periodic problem solving
- **Monitoring**: Integrate with monitoring and alerting systems
- **Multiple Problem Types**: Support for different SQL problem categories

## License

This project is for educational and demonstration purposes.

## Support

For issues and questions, please refer to the Spring Boot documentation or create an issue in the project repository. 