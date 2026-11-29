package com.teamcoworkers.hostera.platform.shared.interfaces.rest;

import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ProblemDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Answers the requests that the REST layer cannot bind or validate with the same problem details as
 * the business rules of the bounded contexts: {@code 400} with the {@code InvalidInput} title and, for
 * invalid fields, an {@code errors} map with the messages of each field.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** A client that accepts none of the formats of the endpoint gets 406 without a body, since no format fits it. */
    @ExceptionHandler(org.springframework.web.HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<Void> handleNotAcceptable(org.springframework.web.HttpMediaTypeNotAcceptableException exception) {
        return ResponseEntity.status(org.springframework.http.HttpStatus.NOT_ACCEPTABLE).build();
    }

    @ExceptionHandler(ContextErrorException.class)
    public ResponseEntity<ProblemDetail> handleContextError(ContextErrorException exception) {
        return ProblemDetails.toResponse(exception.error());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
        Map<String, List<String>> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error -> errors
                .computeIfAbsent(error.getField(), field -> new ArrayList<>())
                .add(error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage()));
        exception.getBindingResult().getGlobalErrors().forEach(error -> errors
                .computeIfAbsent(error.getObjectName(), field -> new ArrayList<>())
                .add(error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage()));
        return invalidInput(errors);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ProblemDetail> handleHandlerMethodValidation(HandlerMethodValidationException exception) {
        Map<String, List<String>> errors = new LinkedHashMap<>();
        exception.getParameterValidationResults().forEach(result -> result.getResolvableErrors().forEach(error -> errors
                .computeIfAbsent(result.getMethodParameter().getParameterName() == null ? "request"
                        : result.getMethodParameter().getParameterName(), field -> new ArrayList<>())
                .add(error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage())));
        return invalidInput(errors);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class, MissingRequestHeaderException.class})
    public ResponseEntity<ProblemDetail> handleUnreadableRequest(Exception exception) {
        return ProblemDetails.toInvalidInputResponse(null);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> handleIllegalArgument(IllegalArgumentException exception) {
        return ProblemDetails.toInvalidInputResponse(exception.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemDetail> handleNoResourceFound(NoResourceFoundException exception) {
        return ProblemDetails.toResponse(ProblemDetails.toProblemDetail(HttpStatus.NOT_FOUND, "NotFound",
                ProblemDetails.message("Common.NotFound", "The specified resource was not found.")));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ProblemDetail> handleMethodNotSupported(HttpRequestMethodNotSupportedException exception) {
        return ProblemDetails.toResponse(ProblemDetails.toProblemDetail(HttpStatus.METHOD_NOT_ALLOWED, "MethodNotAllowed",
                exception.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleException(Exception exception) {
        LOGGER.error("Unexpected error", exception);
        return ProblemDetails.toResponse(ProblemDetails.toProblemDetail(HttpStatus.INTERNAL_SERVER_ERROR, "UnexpectedError",
                ProblemDetails.message("Common.UnexpectedError", "The platform could not complete the request.")));
    }

    private static ResponseEntity<ProblemDetail> invalidInput(Map<String, List<String>> errors) {
        var problem = ProblemDetails.toProblemDetail(HttpStatus.BAD_REQUEST, ProblemDetails.INVALID_INPUT,
                ProblemDetails.message("Common.InvalidInput", "One or more values are not valid."));
        if (!errors.isEmpty()) problem.setProperty("errors", errors);
        return ProblemDetails.toResponse(problem);
    }
}
