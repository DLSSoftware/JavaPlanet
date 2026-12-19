package com.example.errorhandling.controller;

import com.example.errorhandling.service.DuplicateEmailException;
import com.example.errorhandling.service.StudentNotFoundException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

// Catches exceptions from every controller and turns them into one consistent JSON shape:
// { timestamp, status, error, message, path, errors: { field: message } }
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. @Valid @RequestBody failed -> field-level errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleBodyValidation(MethodArgumentNotValidException ex,
                                                                    HttpServletRequest request) {
        Map<String, String> errors = new TreeMap<>();
        ex.getBindingResult().getFieldErrors().forEach(fieldError ->
                errors.merge(fieldError.getField(), fieldError.getDefaultMessage(),
                        (first, second) -> first + "; " + second));
        return build(HttpStatus.BAD_REQUEST, "Validation Failed",
                "Input validation failed for " + errors.size() + " field(s)", request, errors);
    }

    // 2. Rules on @RequestParam / @PathVariable failed
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleParamValidation(ConstraintViolationException ex,
                                                                     HttpServletRequest request) {
        Map<String, String> errors = new TreeMap<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            String path = violation.getPropertyPath().toString();            // e.g. getByAge.age
            String field = path.substring(path.lastIndexOf('.') + 1);        // -> age
            errors.merge(field, violation.getMessage(), (first, second) -> first + "; " + second);
        }
        return build(HttpStatus.BAD_REQUEST, "Validation Failed",
                "Input validation failed for " + errors.size() + " field(s)", request, errors);
    }

    // 3. Broken JSON, or a value of the wrong type (for example "age": "abc")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableBody(HttpMessageNotReadableException ex,
                                                                    HttpServletRequest request) {
        Map<String, String> errors = new TreeMap<>();
        String message = "Malformed JSON request";
        if (ex.getCause() instanceof InvalidFormatException invalid && !invalid.getPath().isEmpty()) {
            String field = invalid.getPath().get(invalid.getPath().size() - 1).getFieldName();
            if (field != null) {
                errors.put(field, "Invalid value '" + invalid.getValue()
                        + "'. Expected type: " + invalid.getTargetType().getSimpleName());
                message = "Invalid value for field '" + field + "'";
            }
        }
        return build(HttpStatus.BAD_REQUEST, "Bad Request", message, request, errors);
    }

    // 4. URL value of the wrong type (for example /students/abc or ?age=abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                                  HttpServletRequest request) {
        String type = ex.getRequiredType() == null ? "valid value" : ex.getRequiredType().getSimpleName();
        Map<String, String> errors = new TreeMap<>();
        errors.put(ex.getName(), "Invalid value '" + ex.getValue() + "'. Expected type: " + type);
        return build(HttpStatus.BAD_REQUEST, "Bad Request",
                "Invalid value for parameter '" + ex.getName() + "'", request, errors);
    }

    // 5. A required request parameter is missing
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParam(MissingServletRequestParameterException ex,
                                                                  HttpServletRequest request) {
        Map<String, String> errors = new TreeMap<>();
        errors.put(ex.getParameterName(), "Parameter is required");
        return build(HttpStatus.BAD_REQUEST, "Bad Request",
                "Missing parameter '" + ex.getParameterName() + "'", request, errors);
    }

    // 6. Business rule: email already registered -> field-level error on "email"
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateEmail(DuplicateEmailException ex,
                                                                    HttpServletRequest request) {
        Map<String, String> errors = new TreeMap<>();
        errors.put("email", ex.getEmail() + " is already registered");
        return build(HttpStatus.CONFLICT, "Conflict", "Email already registered", request, errors);
    }

    // 7. Student id not found
    @ExceptionHandler(StudentNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(StudentNotFoundException ex,
                                                              HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request, null);
    }

    // 8. Anything unexpected: a safe message, no internal details leaked
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleOthers(Exception ex, HttpServletRequest request) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
                "Something went wrong. Please try again later.", request, null);
    }

    private ResponseEntity<Map<String, Object>> build(HttpStatus status, String error, String message,
                                                      HttpServletRequest request, Map<String, String> errors) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        body.put("path", request.getRequestURI());
        if (errors != null && !errors.isEmpty()) {
            body.put("errors", errors);
        }
        return ResponseEntity.status(status).body(body);
    }
}
