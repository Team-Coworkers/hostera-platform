package com.teamcoworkers.hostera.platform.rooms.application.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Sets the price of each night from the start to the end date, both included; a {@code null} amount removes the daily rates, so the nights cost the base rate again. */
public record SetDailyRatesCommand(Long ratePlanId, Long roomTypeId, LocalDate startDate, LocalDate endDate, BigDecimal amount) {
}
