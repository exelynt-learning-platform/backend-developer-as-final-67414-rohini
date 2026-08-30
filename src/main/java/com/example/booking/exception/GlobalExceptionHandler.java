package com.example.booking.exception;

import com.example.booking.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ErrorResponse e(
            HttpStatus s,
            String m,
            HttpServletRequest r) {

        return new ErrorResponse(
                LocalDateTime.now(),
                s.value(),
                s.getReasonPhrase(),
                m,
                r.getRequestURI()
        );
    }

    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<ErrorResponse> notFound(
            NotFoundException x,
            HttpServletRequest r) {

        return ResponseEntity
                .status(404)
                .body(e(HttpStatus.NOT_FOUND, x.getMessage(), r));
    }

    @ExceptionHandler(BadRequestException.class)
    ResponseEntity<ErrorResponse> bad(
            BadRequestException x,
            HttpServletRequest r) {

        return ResponseEntity
                .badRequest()
                .body(e(HttpStatus.BAD_REQUEST, x.getMessage(), r));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> validation(
            MethodArgumentNotValidException x,
            HttpServletRequest r) {

        String m = x.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .collect(Collectors.joining(", "));

        return ResponseEntity
                .badRequest()
                .body(e(HttpStatus.BAD_REQUEST, m, r));
    }

    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<ErrorResponse> creds(
            BadCredentialsException x,
            HttpServletRequest r) {

        return ResponseEntity
                .status(401)
                .body(e(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid username or password",
                        r
                ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ErrorResponse> illegal(
            IllegalArgumentException x,
            HttpServletRequest r) {

        return ResponseEntity
                .badRequest()
                .body(e(HttpStatus.BAD_REQUEST, x.getMessage(), r));
    }
}