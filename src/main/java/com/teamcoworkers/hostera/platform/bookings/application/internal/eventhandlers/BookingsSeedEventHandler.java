package com.teamcoworkers.hostera.platform.bookings.application.internal.eventhandlers;

import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Payment;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.BookingStatus;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.CancellationReason;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.DocumentType;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.GuestDetails;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.PaymentMethod;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.PreferredLanguage;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.RoomCondition;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.StayDetails;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.BookingRepository;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.PaymentRepository;
import com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.assemblers.BookingPersistenceAssembler;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.SeedCalendar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Loads the demonstration bookings and payments on an empty database, from
 * {@code seed/bookings.json} and {@code seed/payments.json}, in the order that keeps their
 * identifiers. They are history, so they are saved as they are instead of going through the
 * checks of a new booking. It runs after the rooms seed.
 */
@Service
public class BookingsSeedEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookingsSeedEventHandler.class);

    private record BookingRow(Long propertyId, String code, String status, String guestName, String guestEmail, String guestPhone,
                              String preferredLanguage, LocalDate checkInDate, LocalDate checkOutDate, Integer guests, Long roomTypeId,
                              Long roomId, Long ratePlanId, BigDecimal totalAmount, String guestRequest, LocalDate createdAt,
                              Instant confirmedAt, String confirmedBy, Instant cancelledAt, String cancelledBy, String cancellationReason,
                              String cancellationNote, Instant noShowAt, String noShowBy, Instant checkedInAt, String checkedInBy,
                              String guestDocumentType, String guestDocumentNumber, Instant checkedOutAt, String checkedOutBy,
                              String roomCondition, String departureNote) {
    }

    private record BookingsFile(List<BookingRow> bookings) {
    }

    private record PaymentRow(Long propertyId, Long bookingId, BigDecimal amount, String method, Instant paidAt, String reference,
                              String recordedBy) {
    }

    private record PaymentsFile(List<PaymentRow> payments) {
    }

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final SeedCalendar seedCalendar;
    private final boolean seedEnabled;
    private final JsonMapper jsonMapper = JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();

    public BookingsSeedEventHandler(BookingRepository bookingRepository, PaymentRepository paymentRepository, SeedCalendar seedCalendar,
                                    @Value("${app.seed.enabled:true}") boolean seedEnabled) {
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
        this.seedCalendar = seedCalendar;
        this.seedEnabled = seedEnabled;
    }

    @Order(25)
    @EventListener
    public void on(ApplicationReadyEvent event) {
        if (!seedEnabled || bookingRepository.count() > 0) return;
        var bookings = read("seed/bookings.json", BookingsFile.class).bookings();
        var payments = read("seed/payments.json", PaymentsFile.class).payments();
        bookings.forEach(row -> bookingRepository.save(toBooking(row)));
        payments.forEach(row -> paymentRepository.save(Payment.reconstitute(null, row.propertyId(), row.bookingId(), row.amount(),
                PaymentMethod.fromValue(row.method()), seedCalendar.shift(row.paidAt()), row.reference(), BookingPersistenceAssembler.operator(row.recordedBy()), null)));
        LOGGER.info("Seeded {} bookings and {} payments, moved {} days to today", bookings.size(), payments.size(),
                seedCalendar.offsetDays());
    }

    private Booking toBooking(BookingRow row) {
        var guest = new GuestDetails(row.guestName(), row.guestEmail(), row.guestPhone(),
                row.preferredLanguage() == null ? PreferredLanguage.ES : PreferredLanguage.fromValue(row.preferredLanguage()));
        var stay = new StayDetails(seedCalendar.shift(row.checkInDate()), seedCalendar.shift(row.checkOutDate()), row.guests(), row.roomTypeId(), row.roomId(), row.ratePlanId());
        return Booking.reconstitute(null, row.propertyId(), 1, row.code(), BookingStatus.fromValue(row.status()), guest, stay,
                row.totalAmount(), row.guestRequest(), row.createdAt() == null ? null : seedCalendar.shift(row.createdAt()).atStartOfDay().toInstant(ZoneOffset.UTC),
                seedCalendar.shift(row.confirmedAt()), BookingPersistenceAssembler.operator(row.confirmedBy()), seedCalendar.shift(row.cancelledAt()),
                BookingPersistenceAssembler.operator(row.cancelledBy()),
                blank(row.cancellationReason()) ? null : CancellationReason.fromValue(row.cancellationReason()), row.cancellationNote(),
                seedCalendar.shift(row.noShowAt()), BookingPersistenceAssembler.operator(row.noShowBy()), seedCalendar.shift(row.checkedInAt()),
                BookingPersistenceAssembler.operator(row.checkedInBy()),
                blank(row.guestDocumentType()) ? null : DocumentType.fromValue(row.guestDocumentType()), row.guestDocumentNumber(),
                seedCalendar.shift(row.checkedOutAt()), BookingPersistenceAssembler.operator(row.checkedOutBy()),
                blank(row.roomCondition()) ? null : RoomCondition.fromValue(row.roomCondition()), row.departureNote());
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private <T> T read(String path, Class<T> type) {
        try (InputStream input = new ClassPathResource(path).getInputStream()) {
            return jsonMapper.readValue(input, type);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the seed file " + path, e);
        }
    }
}
