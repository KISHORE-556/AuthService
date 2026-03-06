package dev.kishore.authservice.Controller;

import dev.kishore.authservice.Service.ExampleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Example Controller demonstrating AOP logging
 *
 * All service methods called from this controller will be logged automatically by LoggingAspect
 */
@RestController
@RequestMapping("/demo")
@CrossOrigin(origins = "*")
public class DemoController {

    private final ExampleService exampleService;

    public DemoController(ExampleService exampleService) {
        this.exampleService = exampleService;
    }

    /**
     * Demonstrates logging of simple method with two integer parameters
     *
     * GET /demo/sum?a=10&b=20
     */
    @GetMapping("/sum")
    public ResponseEntity<Map<String, Object>> sum(
            @RequestParam(defaultValue = "10") int a,
            @RequestParam(defaultValue = "20") int b) {

        int result = exampleService.calculateSum(a, b);

        return ResponseEntity.ok(
            Map.of(
                "operation", "sum",
                "a", a,
                "b", b,
                "result", result
            )
        );
    }

    /**
     * Demonstrates logging with string parameters and exception handling
     *
     * GET /demo/process-user?username=john&email=john@example.com
     */
    @GetMapping("/process-user")
    public ResponseEntity<Map<String, Object>> processUser(
            @RequestParam String username,
            @RequestParam String email) {

        String result = exampleService.processUserData(username, email);

        return ResponseEntity.ok(
            Map.of(
                "message", result,
                "status", "success"
            )
        );
    }

    /**
     * Demonstrates exception logging
     *
     * GET /demo/divide?dividend=100&divisor=0  (will throw exception)
     */
    @GetMapping("/divide")
    public ResponseEntity<Map<String, Object>> divide(
            @RequestParam double dividend,
            @RequestParam double divisor) {

        double result = exampleService.divideNumbers(dividend, divisor);

        return ResponseEntity.ok(
            Map.of(
                "dividend", dividend,
                "divisor", divisor,
                "result", result
            )
        );
    }

    /**
     * Demonstrates execution time logging for long-running operations
     *
     * GET /demo/long-operation?task=DataProcessing&duration=2000
     */
    @GetMapping("/long-operation")
    public ResponseEntity<Map<String, Object>> longOperation(
            @RequestParam(defaultValue = "LongTask") String task,
            @RequestParam(defaultValue = "2000") int duration) {

        String result = exampleService.performLongOperation(task, duration);

        return ResponseEntity.ok(
            Map.of(
                "message", result,
                "durationMs", duration
            )
        );
    }

    /**
     * Demonstrates null return value logging
     *
     * GET /demo/get-data?key=test
     */
    @GetMapping("/get-data")
    public ResponseEntity<Map<String, Object>> getData(
            @RequestParam(defaultValue = "test") String key) {

        String result = exampleService.getOptionalData(key);

        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("data", result);

        return ResponseEntity.ok(response);
    }

    /**
     * Demonstrates logging with multiple parameters
     *
     * POST /demo/create-user
     * Body: {
     *   "name": "John Doe",
     *   "email": "john@example.com",
     *   "age": 25,
     *   "active": true
     * }
     */
    @PostMapping("/create-user")
    public ResponseEntity<Map<String, Object>> createUser(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam int age,
            @RequestParam(defaultValue = "true") boolean active) {

        String result = exampleService.createUser(name, email, age, active);

        return ResponseEntity.ok(
            Map.of(
                "message", result,
                "status", "created"
            )
        );
    }

    /**
     * Demonstrates logging with array parameters
     *
     * GET /demo/sum-array?numbers=10,20,30,40,50
     */
    @GetMapping("/sum-array")
    public ResponseEntity<Map<String, Object>> sumArray(
            @RequestParam(defaultValue = "10,20,30") String numbers) {

        // Parse comma-separated numbers
        int[] numbersArray = java.util.Arrays.stream(numbers.split(","))
                .mapToInt(Integer::parseInt)
                .toArray();

        int result = exampleService.sumArray(numbersArray);

        return ResponseEntity.ok(
            Map.of(
                "numbers", numbersArray,
                "sum", result
            )
        );
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Demo service is running!");
    }
}

