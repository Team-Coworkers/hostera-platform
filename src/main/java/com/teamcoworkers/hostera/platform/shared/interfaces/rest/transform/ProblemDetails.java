package com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform;

import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.text.MessageFormat;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Builds the RFC 9457 problem details with which the platform rejects a request. The {@code title}
 * carries a stable error code that clients can map, such as {@code DuplicateRoomNumber}, and the
 * {@code detail} describes it in English or Spanish according to the {@code Accept-Language} header.
 */
public final class ProblemDetails {
    /** Code of a request whose values are not valid. */
    public static final String INVALID_INPUT = "InvalidInput";

    private static final String MESSAGES_BASENAME = "messages";

    private ProblemDetails() {
    }

    /** @return the problem detail of an error of a bounded context */
    public static ProblemDetail toProblemDetail(ContextError error) {
        return toProblemDetail(error.status(), error.code(), message(error.messageKey(), error.code()));
    }

    /** @return the problem detail with the given status, code and already localized detail */
    public static ProblemDetail toProblemDetail(HttpStatusCode status, String code, String detail) {
        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(code);
        problem.setProperty("code", code);
        return problem;
    }

    /** @return the response that rejects the request with an error of a bounded context */
    public static ResponseEntity<ProblemDetail> toResponse(ContextError error) {
        return toResponse(toProblemDetail(error));
    }

    /** @return the response that carries the problem detail with its status */
    public static ResponseEntity<ProblemDetail> toResponse(ProblemDetail problem) {
        return ResponseEntity.status(problem.getStatus()).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem);
    }

    /** @return the response for a request whose values are not valid, with the given detail or the common message */
    public static ResponseEntity<ProblemDetail> toInvalidInputResponse(String detail) {
        var message = detail == null || detail.isBlank() ? message("Common.InvalidInput", "One or more values are not valid.") : detail;
        return toResponse(toProblemDetail(HttpStatus.BAD_REQUEST, INVALID_INPUT, message));
    }

    /**
     * @return the message of the key in the language of the request, or the fallback when the bundles do not define it
     */
    public static String message(String key, String fallback, Object... arguments) {
        try {
            var bundle = ResourceBundle.getBundle(MESSAGES_BASENAME, LocaleContextHolder.getLocale());
            if (!bundle.containsKey(key)) return fallback;
            var template = bundle.getString(key);
            return arguments.length == 0 ? template : MessageFormat.format(template, arguments);
        } catch (MissingResourceException exception) {
            return fallback;
        }
    }
}
