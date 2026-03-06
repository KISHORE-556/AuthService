package dev.kishore.authservice.Aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Logging Aspect for cross-cutting concern of method execution logging
 *
 * This aspect intercepts all method calls in the Service layer and logs:
 * - Method name and class name
 * - Input parameters
 * - Execution time
 * - Any exceptions that occur
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    /**
     * Around advice that intercepts all service layer methods
     *
     * Pointcut expression explanation:
     * - execution: matches method execution joinpoints
     * - *: any return type
     * - dev.kishore.authservice.Service.*: Service package classes
     * - *: any method name
     * - (..): any parameters
     *
     * @param joinPoint contains information about the intercepted method
     * @return the result returned by the actual method
     * @throws Throwable any exception thrown by the actual method
     */
    @Around("execution(* dev.kishore.authservice.Service.*.*(..))")
    public Object logMethodExecution(ProceedingJoinPoint joinPoint) throws Throwable {

        // Extract method metadata
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        String methodName = methodSignature.getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();

        // Extract input parameters
        Object[] args = joinPoint.getArgs();
        String[] paramNames = methodSignature.getParameterNames();

        // Record start time
        long startTime = System.currentTimeMillis();

        // Log method entry
        logMethodEntry(className, methodName, paramNames, args);

        Object result = null;
        try {
            // Execute the actual method
            result = joinPoint.proceed();

            // Log method exit with successful execution
            logMethodExit(className, methodName, result, startTime);

            return result;

        } catch (Exception ex) {
            // Log method exit with exception
            logMethodException(className, methodName, ex, startTime);
            throw ex;
        }
    }

    /**
     * Log method entry with parameters
     */
    private void logMethodEntry(String className, String methodName, String[] paramNames, Object[] args) {
        StringBuilder sb = new StringBuilder();
        sb.append("┌─ METHOD ENTRY\n");
        sb.append("│  Class: ").append(className).append("\n");
        sb.append("│  Method: ").append(methodName).append("\n");

        if (args.length > 0) {
            sb.append("│  Parameters: ").append(paramNames.length > 0 ? "\n" : "");
            for (int i = 0; i < args.length; i++) {
                String paramValue = formatParameter(args[i]);
                sb.append("│    - ").append(paramNames[i]).append(" = ").append(paramValue);
                if (i < args.length - 1) sb.append("\n");
            }
        } else {
            sb.append("│  Parameters: None");
        }
        sb.append("\n└─────────────────────────────────\n");

        logger.info(sb.toString());
    }

    /**
     * Log method exit with return value and execution time
     */
    private void logMethodExit(String className, String methodName, Object result, long startTime) {
        long executionTime = System.currentTimeMillis() - startTime;

        StringBuilder sb = new StringBuilder();
        sb.append("┌─ METHOD EXIT (SUCCESS)\n");
        sb.append("│  Class: ").append(className).append("\n");
        sb.append("│  Method: ").append(methodName).append("\n");
        sb.append("│  Execution Time: ").append(executionTime).append(" ms\n");

        if (result != null) {
            String resultValue = formatParameter(result);
            sb.append("│  Return Value: ").append(resultValue).append("\n");
        } else {
            sb.append("│  Return Value: null\n");
        }

        sb.append("└─────────────────────────────────\n");

        logger.info(sb.toString());
    }

    /**
     * Log method exit with exception details
     */
    private void logMethodException(String className, String methodName, Exception exception, long startTime) {
        long executionTime = System.currentTimeMillis() - startTime;

        StringBuilder sb = new StringBuilder();
        sb.append("┌─ METHOD EXIT (EXCEPTION)\n");
        sb.append("│  Class: ").append(className).append("\n");
        sb.append("│  Method: ").append(methodName).append("\n");
        sb.append("│  Execution Time: ").append(executionTime).append(" ms\n");
        sb.append("│  Exception Type: ").append(exception.getClass().getSimpleName()).append("\n");
        sb.append("│  Exception Message: ").append(exception.getMessage()).append("\n");
        sb.append("└─────────────────────────────────\n");

        logger.error(sb.toString(), exception);
    }

    /**
     * Format parameter value for logging (handles arrays and collections)
     */
    private String formatParameter(Object param) {
        if (param == null) {
            return "null";
        }

        if (param instanceof String) {
            return "\"" + param + "\"";
        }

        if (param instanceof Object[]) {
            return Arrays.toString((Object[]) param);
        }

        if (param.getClass().getName().startsWith("java.util.")) {
            return param.toString();
        }

        // For complex objects, return class name with hashcode
        return param.getClass().getSimpleName() + "@" + Integer.toHexString(param.hashCode());
    }
}

