package dev.kishore.authservice.Service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class to demonstrate AOP logging in action
 *
 * When you run these tests, you'll see logs printed to the console from LoggingAspect
 * This demonstrates that the aspect is correctly intercepting service method calls
 */
@SpringBootTest
class ExampleServiceTest {

    @Autowired
    private ExampleService exampleService;

    /**
     * Test: Simple calculation method
     * Expected Logs:
     * - METHOD ENTRY with parameters a=10, b=20
     * - METHOD EXIT with result=30 and execution time
     */
    @Test
    void testCalculateSum() {
        int result = exampleService.calculateSum(10, 20);
        assertEquals(30, result, "Sum should be 30");
    }

    /**
     * Test: Method with string parameters
     * Expected Logs:
     * - METHOD ENTRY with email and username
     * - METHOD EXIT with processed result
     */
    @Test
    void testProcessUserDataSuccess() {
        String result = exampleService.processUserData("john_doe", "john@example.com");
        assertTrue(result.contains("john_doe"));
        assertTrue(result.contains("john@example.com"));
    }

    /**
     * Test: Exception handling
     * Expected Logs:
     * - METHOD ENTRY with parameters
     * - METHOD EXIT (EXCEPTION) with exception type and message
     * - Full stack trace logged
     */
    @Test
    void testProcessUserDataWithInvalidEmail() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> exampleService.processUserData("john", "invalid-email")
        );
        assertEquals("Invalid email format", exception.getMessage());
    }

    /**
     * Test: Arithmetic exception logging
     * Expected Logs:
     * - METHOD ENTRY with dividend=100, divisor=0
     * - METHOD EXIT (EXCEPTION) with ArithmeticException
     */
    @Test
    void testDivideByZero() {
        ArithmeticException exception = assertThrows(
                ArithmeticException.class,
                () -> exampleService.divideNumbers(100, 0)
        );
        assertEquals("Cannot divide by zero", exception.getMessage());
    }

    /**
     * Test: Successful division
     * Expected Logs:
     * - METHOD ENTRY with parameters
     * - METHOD EXIT with result
     */
    @Test
    void testDivisionSuccess() {
        double result = exampleService.divideNumbers(100, 2);
        assertEquals(50.0, result);
    }

    /**
     * Test: Long-running operation
     * Expected Logs:
     * - METHOD ENTRY
     * - METHOD EXIT with execution time (should be >= 1000ms)
     */
    @Test
    void testPerformLongOperation() {
        long startTime = System.currentTimeMillis();
        String result = exampleService.performLongOperation("TestTask", 1000);
        long actualTime = System.currentTimeMillis() - startTime;

        assertTrue(result.contains("TestTask"));
        assertTrue(actualTime >= 1000, "Should take at least 1000ms");
    }

    /**
     * Test: Null return value
     * Expected Logs:
     * - METHOD ENTRY
     * - METHOD EXIT with Return Value: null
     */
    @Test
    void testGetOptionalDataReturnsNull() {
        String result = exampleService.getOptionalData("empty");
        assertNull(result, "Should return null for 'empty' key");
    }

    /**
     * Test: Non-null return value
     * Expected Logs:
     * - METHOD ENTRY with key parameter
     * - METHOD EXIT with actual data
     */
    @Test
    void testGetOptionalDataReturnsValue() {
        String result = exampleService.getOptionalData("test");
        assertNotNull(result);
        assertTrue(result.contains("test"));
    }

    /**
     * Test: Multiple parameters
     * Expected Logs:
     * - METHOD ENTRY with all 4 parameters
     * - METHOD EXIT with formatted result
     */
    @Test
    void testCreateUserWithMultipleParams() {
        String result = exampleService.createUser("Alice", "alice@example.com", 28, true);
        assertTrue(result.contains("Alice"));
        assertTrue(result.contains("alice@example.com"));
        assertTrue(result.contains("28"));
        assertTrue(result.contains("true"));
    }

    /**
     * Test: Array parameters
     * Expected Logs:
     * - METHOD ENTRY with array in bracket notation: [1, 2, 3, 4, 5]
     * - METHOD EXIT with sum
     */
    @Test
    void testSumArray() {
        int[] numbers = {1, 2, 3, 4, 5};
        int result = exampleService.sumArray(numbers);
        assertEquals(15, result, "Sum of 1+2+3+4+5 should be 15");
    }

    /**
     * Test: Large array
     * Expected Logs:
     * - METHOD ENTRY with large array
     * - METHOD EXIT with execution time
     */
    @Test
    void testSumLargeArray() {
        int[] numbers = new int[1000];
        for (int i = 0; i < numbers.length; i++) {
            numbers[i] = i + 1;
        }
        int result = exampleService.sumArray(numbers);
        assertEquals(500500, result, "Sum should be 500500");
    }

    /**
     * Test: Verify proxy is applied
     * This test verifies that Spring has created a proxy for the service
     * The proxy class name contains "EnhancerBySpringCGLIB" or "Proxy"
     */
    @Test
    void testAopProxyIsApplied() {
        String className = exampleService.getClass().getName();
        assertTrue(
                className.contains("EnhancerBySpringCGLIB") ||
                className.contains("Proxy"),
                "Service should be proxied by Spring AOP. Actual class: " + className
        );
    }
}

