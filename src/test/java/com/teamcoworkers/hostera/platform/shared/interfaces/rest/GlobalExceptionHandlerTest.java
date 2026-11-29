package com.teamcoworkers.hostera.platform.shared.interfaces.rest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    @AfterEach
    void clearLocale() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void anUnexpectedErrorIsDescribedInTheLanguageOfTheRequest() {
        LocaleContextHolder.setLocale(Locale.forLanguageTag("es"));

        var response = new GlobalExceptionHandler().handleException(new RuntimeException("boom"));
        var problem = Objects.requireNonNull(response.getBody());

        assertEquals(500, response.getStatusCode().value());
        assertEquals("UnexpectedError", problem.getTitle());
        assertEquals("La plataforma no pudo completar la solicitud.", problem.getDetail());
    }

    @Test
    void anIllegalArgumentIsAnInvalidInputWithItsMessage() {
        LocaleContextHolder.setLocale(Locale.ENGLISH);

        var response = new GlobalExceptionHandler().handleIllegalArgument(new IllegalArgumentException("'x' is not a valid status."));
        var problem = Objects.requireNonNull(response.getBody());

        assertEquals(400, response.getStatusCode().value());
        assertEquals("InvalidInput", problem.getTitle());
        assertEquals("InvalidInput", problem.getProperties().get("code"));
        assertEquals("'x' is not a valid status.", problem.getDetail());
    }
}
