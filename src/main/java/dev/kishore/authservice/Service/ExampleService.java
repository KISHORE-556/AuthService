package dev.kishore.authservice.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Example Service class demonstrating AOP logging
 *
 * All methods in this service will be automatically logged by the LoggingAspect.
 * Notice how there's NO logging code in the business logic - it's all handled by AOP!
 */
@Service
public class ExampleService {

    private static final Logger logger = LoggerFactory.getLogger(ExampleService.class);

    /**
     * Simple method that calculates sum of two numbers
     * This method will be logged automatically by LoggingAspect
     */
    public int calculateSum(int a, int b) {
        // Pure business logic - no logging code needed
        return a + b;
    }

    /**
     * Method that processes user data
     * Demonstrates logging with string parameters
     */
    public String processUserData(String username, String email) {
        // Simulate some processing
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }

        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format");
        }

        // Business logic
        String result = String.format("User %s with email %s processed successfully", username, email);
        return result;
    }

    /**
     * Method that demonstrates exception handling in logging
     * The aspect will catch and log any exception
     */
    public double divideNumbers(double dividend, double divisor) {
        if (divisor == 0) {
            throw new ArithmeticException("Cannot divide by zero");
        }
        return dividend / divisor;
    }

    /**
     * Method that performs a long-running operation
     * The aspect will log the execution time
     */
    public String performLongOperation(String taskName, int durationMs) {
        try {
            logger.debug("Executing task: {}", taskName);
            Thread.sleep(durationMs);
            return "Task '" + taskName + "' completed successfully";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Task interrupted", e);
        }
    }

    /**
     * Method that returns null to demonstrate null handling in logging
     */
    public String getOptionalData(String key) {
        // Simulate database lookup that returns null
        if ("empty".equals(key)) {
            return null;
        }
        return "Data for key: " + key;
    }

    /**
     * Method with multiple parameters to demonstrate parameter logging
     */
    public String createUser(String name, String email, int age, boolean isActive) {
        return String.format("User created: name=%s, email=%s, age=%d, active=%b",
                            name, email, age, isActive);
    }

    /**
     * Method with array parameters
     */
    public int sumArray(int[] numbers) {
        int sum = 0;
        for (int num : numbers) {
            sum += num;
        }
        return sum;
    }
}

