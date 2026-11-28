package com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform;

import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import java.util.function.Function;

/**
 * Turns the {@link Result} of an application service into a response: the resource of the value
 * with the success status, or the problem detail of the error of the bounded context.
 */
public final class ContextResponses {
    private ContextResponses() {
    }

    /** @return the resource of the value with the status, or the problem detail of the error */
    public static <T, R, E extends ContextError> ResponseEntity<?> fromResult(Result<T, E> result, Function<T, R> toResource,
                                                                              HttpStatusCode status) {
        return switch (result) {
            case Result.Success<T, E> success -> ResponseEntity.status(status).body(toResource.apply(success.value()));
            case Result.Failure<T, E> failure -> ProblemDetails.toResponse(failure.error());
        };
    }

    /** @return the resource of the value with {@code 200 OK}, or the problem detail of the error */
    public static <T, R, E extends ContextError> ResponseEntity<?> ok(Result<T, E> result, Function<T, R> toResource) {
        return fromResult(result, toResource, HttpStatus.OK);
    }

    /** @return {@code 204 No Content}, or the problem detail of the error */
    public static <T, E extends ContextError> ResponseEntity<?> noContent(Result<T, E> result) {
        return switch (result) {
            case Result.Success<T, E> success -> ResponseEntity.noContent().build();
            case Result.Failure<T, E> failure -> ProblemDetails.toResponse(failure.error());
        };
    }
}
