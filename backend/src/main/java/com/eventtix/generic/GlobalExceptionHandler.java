package com.eventtix.generic;

import com.eventtix.generic.dtos.ErrorDto;
import com.eventtix.generic.exceptions.FriendlyException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.exc.MismatchedInputException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, List<String>> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach((fieldError) -> {
            String fieldName = fieldError.getField();
            String errorMessage = fieldError.getDefaultMessage();
            if (errors.containsKey(fieldName)) {
                errors.get(fieldName).add(errorMessage);
            }
            else {
                errors.put(fieldName, new ArrayList<>(List.of(errorMessage)));
            }
        });
        return ResponseEntity.badRequest().body(new ErrorDto(null, errors));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDto> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        String message = "Invalid format";
        String fieldName = "requestBody";
        Map<String, List<String>> errors = new HashMap<>();
        Throwable cause = ex.getCause();

        switch (cause) {
            case InvalidFormatException ife -> {
                if (ife.getPath() != null && !ife.getPath().isEmpty()) {
                    fieldName = ife.getPath().getFirst().getPropertyName();
                }
                String fieldErrorMessage = String.format("Value of invalid format: '%s' (instead of type: '%s') for field '%s'",
                        ife.getValue(),
                        ife.getTargetType().getSimpleName(),
                        fieldName);
                errors.put(fieldName, new ArrayList<>(List.of(fieldErrorMessage)));
            }
            case MismatchedInputException mie -> {
                if (mie.getPath() != null && mie.getPath().getFirst() != null) {
                    fieldName = mie.getPath().getFirst().getPropertyName();
                }
                String fieldErrorMessage = String.format("Value for field: %s of invalid format: %s instead of type: %s",
                        fieldName,
                        mie.getCurrentToken().name(),
                        mie.getTargetType() != null ? mie.getTargetType().getSimpleName() : "unknown");
                errors.put(fieldName, new ArrayList<>(List.of(fieldErrorMessage)));
            }
            case null -> errors.put(fieldName, new ArrayList<>(List.of("Request body is missing or empty")));
            default -> {}
        }
        return ResponseEntity.badRequest().body(new ErrorDto(message, errors));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorDto> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException ex) {
        String fieldName = ex.getName();
        String fieldType = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown";
        String message = String.format("Value of invalid format: '%s' (instead of type: '%s') for field '%s'", ex.getValue(), fieldType, fieldName);

        if (ex.getParameter().hasParameterAnnotation(PathVariable.class))
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto(message));

        return ResponseEntity.badRequest().body(new ErrorDto(message));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorDto> handleHttpMediaTypeNotSupportedException(HttpMediaTypeNotSupportedException ex) {
        return ResponseEntity.badRequest().body(new ErrorDto("The media type of the request is not supported! Please check the Content-Type header and try again."));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorDto> handleNoResourceFoundException(NoResourceFoundException ex) {
        return ResponseEntity.status(404).body(new ErrorDto("The requested resource was not found!"));
    }

    @ExceptionHandler(FriendlyException.class)
    public ResponseEntity<ErrorDto> handleFriendlyException(FriendlyException ex) {
        return ResponseEntity.status(ex.getHttpStatus()).body(new ErrorDto(ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleUnknownExceptions(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error while processing request [{} {}]: {}",
                request.getMethod(), request.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.internalServerError().body(new ErrorDto("An unknown server error occured! Please try again later."));
    }
}
