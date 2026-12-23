package edu.sst.peertutoringexchange.exception;

import edu.sst.peertutoringexchange.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(TutorProfileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTutorProfileNotFound(TutorProfileNotFoundException ex,
                                                                    HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, new LinkedHashMap<>());
    }

    @ExceptionHandler(TutoringOfferNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTutoringOfferNotFound(TutoringOfferNotFoundException ex,
                                                                     HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, new LinkedHashMap<>());
    }

    @ExceptionHandler(DuplicateTutorProfileEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateTutorProfileEmail(DuplicateTutorProfileEmailException ex,
                                                                          HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request, new LinkedHashMap<>());
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException ex,
                                                              HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request, new LinkedHashMap<>(ex.getErrors()));
    }

    // @Valid on a request body failed
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(MethodArgumentNotValidException ex,
                                                              HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            addError(errors, fieldError.getField(), fieldError.getDefaultMessage());
        }
        for (ObjectError globalError : ex.getBindingResult().getGlobalErrors()) {
            addError(errors, globalError.getObjectName(), globalError.getDefaultMessage());
        }
        return build(HttpStatus.BAD_REQUEST, "Validation failed", request, errors);
    }

    // Constraints on path variables / query parameters failed
    @ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class})
    public ResponseEntity<ErrorResponse> handleParameterValidation(Exception ex, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (ex instanceof ConstraintViolationException violationException) {
            for (ConstraintViolation<?> violation : violationException.getConstraintViolations()) {
                addError(errors, lastNodeName(violation.getPropertyPath()), violation.getMessage());
            }
        }
        return build(HttpStatus.BAD_REQUEST, "Validation failed", request, errors);
    }

    // Unreadable body, wrong parameter type, missing required parameter
    @ExceptionHandler({HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<ErrorResponse> handleMalformedRequest(Exception ex, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        String message;

        if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            String type = mismatch.getRequiredType() == null
                    ? "a valid value" : mismatch.getRequiredType().getSimpleName();
            message = "Parameter '" + mismatch.getName() + "' must be of type " + type;
            errors.put(mismatch.getName(), "must be of type " + type);
        } else if (ex instanceof MissingServletRequestParameterException missing) {
            message = "Required parameter '" + missing.getParameterName() + "' is missing";
            errors.put(missing.getParameterName(), "is required");
        } else {
            message = "Malformed or unreadable request body";
        }
        return build(HttpStatus.BAD_REQUEST, message, request, errors);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
                                                                  HttpServletRequest request) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, ex.getMessage(), request, new LinkedHashMap<>());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex,
                                                                    HttpServletRequest request) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, ex.getMessage(), request, new LinkedHashMap<>());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> catchAll(Exception ex, HttpServletRequest request) {
        // Other framework HTTP errors (e.g. unknown URL -> 404, 406) keep their own 4xx status
        if (ex instanceof org.springframework.web.ErrorResponse frameworkError
                && frameworkError.getStatusCode().is4xxClientError()) {
            HttpStatusCode status = frameworkError.getStatusCode();
            String detail = frameworkError.getBody().getDetail();
            log.debug("Framework HTTP error {} on {}", status.value(), request.getRequestURI(), ex);
            return ResponseEntity.status(status).body(new ErrorResponse(
                    status.value(),
                    detail != null ? detail : "Request failed",
                    request.getRequestURI(),
                    new LinkedHashMap<>()));
        }

        // Real unexpected error: log the cause server-side, return a safe message
        log.error("Unexpected error while handling {} {}", request.getMethod(), request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request, new LinkedHashMap<>());
    }

    // ---------- helpers ----------

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, HttpServletRequest request,
                                                Map<String, String> errors) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), message, request.getRequestURI(), errors));
    }

    private static void addError(Map<String, String> errors, String field, String message) {
        String text = (message == null) ? "invalid value" : message;
        errors.merge(field, text, (existing, added) -> existing.contains(added) ? existing : existing + "; " + added);
    }

    private static String lastNodeName(Path path) {
        String name = "parameter";
        for (Path.Node node : path) {
            if (node.getName() != null) {
                name = node.getName();
            }
        }
        return name;
    }
}