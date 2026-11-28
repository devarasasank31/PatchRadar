package com.patchradar.exception;

import com.patchradar.common.api.ApiError;
import com.patchradar.common.api.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Central exception handling: every failure leaves the API through this class
 * so clients always receive the same {@link ApiResponse} envelope, a stable
 * error code and an appropriate HTTP status.
 *
 * <p>Unexpected exceptions are logged with their stack trace but never
 * serialised back to the caller.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(PatchRadarException.class)
    public ResponseEntity<ApiResponse<Object>> handlePatchRadarException(
            PatchRadarException exception, HttpServletRequest request) {
        if (exception.errorCode().status().is5xxServerError()) {
            log.error("Request {} {} failed: {}", request.getMethod(), request.getRequestURI(),
                    exception.getMessage(), exception);
        } else {
            log.warn("Request {} {} rejected: {} ({})",
                    request.getMethod(), request.getRequestURI(),
                    exception.getMessage(), exception.errorCode().name());
        }
        return respond(exception.errorCode(), exception.getMessage(), List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidation(
            MethodArgumentNotValidException exception, HttpServletRequest request) {
        List<ApiError.FieldError> fieldErrors = exception.getBindingResult().getFieldErrors().stream()
                .map(this::toFieldError)
                .toList();
        List<ObjectError> globalErrors = exception.getBindingResult().getGlobalErrors();
        String message = fieldErrors.isEmpty() && globalErrors.isEmpty()
                ? ErrorCode.VALIDATION_ERROR.defaultMessage()
                : "Validation failed for " + exception.getBindingResult().getObjectName();

        log.warn("Validation failure on {} {}: {}", request.getMethod(), request.getRequestURI(), fieldErrors);
        return respond(ErrorCode.VALIDATION_ERROR, message, fieldErrors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleConstraintViolation(
            ConstraintViolationException exception) {
        List<ApiError.FieldError> fieldErrors = exception.getConstraintViolations().stream()
                .map(violation -> new ApiError.FieldError(violation.getPropertyPath().toString(), violation.getMessage()))
                .toList();
        return respond(ErrorCode.VALIDATION_ERROR, ErrorCode.VALIDATION_ERROR.defaultMessage(), fieldErrors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleUnreadable(HttpMessageNotReadableException exception) {
        log.debug("Unreadable request body", exception);
        return respond(ErrorCode.MALFORMED_REQUEST, ErrorCode.MALFORMED_REQUEST.defaultMessage(), List.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Object>> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception) {
        String message = "Parameter '" + exception.getName() + "' has an invalid value";
        return respond(ErrorCode.INVALID_PARAMETER, message,
                List.of(new ApiError.FieldError(exception.getName(),
                        exception.getValue() == null ? "is required" : "must be of type "
                                + exception.getRequiredType().getSimpleName())));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Object>> handleMissingParameter(
            MissingServletRequestParameterException exception) {
        return respond(ErrorCode.VALIDATION_ERROR, ErrorCode.VALIDATION_ERROR.defaultMessage(),
                List.of(new ApiError.FieldError(exception.getParameterName(), "is required")));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNoResource(NoResourceFoundException exception) {
        return respond(ErrorCode.RESOURCE_NOT_FOUND, "No API endpoint matches this path", List.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException exception) {
        return respond(ErrorCode.METHOD_NOT_ALLOWED,
                "Method " + exception.getMethod() + " is not supported for this endpoint", List.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleMediaType(
            HttpMediaTypeNotSupportedException exception) {
        return respond(ErrorCode.UNSUPPORTED_MEDIA_TYPE, ErrorCode.UNSUPPORTED_MEDIA_TYPE.defaultMessage(), List.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataIntegrity(
            DataIntegrityViolationException exception, HttpServletRequest request) {
        log.warn("Data integrity violation on {} {}", request.getMethod(), request.getRequestURI(), exception);
        return respond(ErrorCode.CONFLICT, "The request violates a data integrity constraint", List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleUnexpected(Exception exception,
                                                                HttpServletRequest request) {
        log.error("Unhandled exception on {} {}", request.getMethod(), request.getRequestURI(), exception);
        return respond(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.defaultMessage(), List.of());
    }

    private ApiError.FieldError toFieldError(FieldError fieldError) {
        return new ApiError.FieldError(fieldError.getField(),
                fieldError.getDefaultMessage() == null ? "is invalid" : fieldError.getDefaultMessage());
    }

    private ResponseEntity<ApiResponse<Object>> respond(ErrorCode code,
                                                        String message,
                                                        List<ApiError.FieldError> fieldErrors) {
        ApiError error = ApiError.of(code.name(), message, fieldErrors);
        return ResponseEntity.status(HttpStatus.valueOf(code.status().value()))
                .body(ApiResponse.failure(error));
    }
}
