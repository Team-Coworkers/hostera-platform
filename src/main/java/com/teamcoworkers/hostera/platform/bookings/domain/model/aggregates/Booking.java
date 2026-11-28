package com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.bookings.domain.model.events.BookingCreatedEvent;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.BookingStatus;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.CancellationReason;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.DocumentType;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.GuestDetails;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.PaymentStatus;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.RoomCondition;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.StayDetails;
import com.teamcoworkers.hostera.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Booking aggregate root: a guest stay at one property, from the request to the check-out.
 * <p>
 * A booking starts pending. It can be confirmed, cancelled, marked as a no-show from its check-in
 * day, or restored to pending while its check-in day has not passed. A confirmed booking is checked
 * in on a night of its stay, with the identity of the guest verified, and checked out once paid.
 * Pending, confirmed and checked-in bookings hold their room and accept payments. Each change
 * increases the version, which clients send back as the ETag of the booking.
 * </p>
 */
@Getter
public class Booking extends AbstractDomainAggregateRoot<Booking> {
    public static final String CODE_PREFIX = "BKG-";

    private Long id;
    private Long propertyId;
    private int version;
    private String code;
    private BookingStatus status;
    private GuestDetails guest;
    private StayDetails stay;
    private BigDecimal totalAmount;
    private String guestRequest;
    private Instant createdAt;
    private Instant confirmedAt;
    private Long confirmedBy;
    private Instant cancelledAt;
    private Long cancelledBy;
    private CancellationReason cancellationReason;
    private String cancellationNote;
    private Instant noShowAt;
    private Long noShowBy;
    private Instant checkedInAt;
    private Long checkedInBy;
    private DocumentType guestDocumentType;
    private String guestDocumentNumber;
    private Instant checkedOutAt;
    private Long checkedOutBy;
    private RoomCondition roomCondition;
    private String departureNote;

    private Booking() {
    }

    /** Creates a pending booking. */
    public Booking(Long propertyId, String code, GuestDetails guest, StayDetails stay, String guestRequest,
                   BigDecimal totalAmount, Instant createdAt, boolean notifyGuest) {
        if (propertyId == null || propertyId <= 0) throw new IllegalArgumentException("Property id must be a positive number");
        if (code == null || code.isBlank()) throw new IllegalArgumentException("The booking code is required");
        this.propertyId = propertyId;
        this.code = code.trim();
        this.status = BookingStatus.PENDING;
        this.version = 1;
        this.createdAt = createdAt;
        applyDetails(guest, stay, guestRequest, totalAmount);
        registerDomainEvent(new BookingCreatedEvent(null, notifyGuest));
    }

    /** Rebuilds a booking that was saved before, with its history. */
    public static Booking reconstitute(Long id, Long propertyId, int version, String code, BookingStatus status, GuestDetails guest,
                                       StayDetails stay, BigDecimal totalAmount, String guestRequest, Instant createdAt,
                                       Instant confirmedAt, Long confirmedBy, Instant cancelledAt, Long cancelledBy,
                                       CancellationReason cancellationReason, String cancellationNote, Instant noShowAt, Long noShowBy,
                                       Instant checkedInAt, Long checkedInBy, DocumentType guestDocumentType, String guestDocumentNumber,
                                       Instant checkedOutAt, Long checkedOutBy, RoomCondition roomCondition, String departureNote) {
        var booking = new Booking();
        booking.id = id;
        booking.propertyId = propertyId;
        booking.version = Math.max(version, 1);
        booking.code = code;
        booking.status = status;
        booking.guest = guest;
        booking.stay = stay;
        booking.totalAmount = totalAmount;
        booking.guestRequest = blankToNull(guestRequest);
        booking.createdAt = createdAt;
        booking.confirmedAt = confirmedAt;
        booking.confirmedBy = confirmedBy;
        booking.cancelledAt = cancelledAt;
        booking.cancelledBy = cancelledBy;
        booking.cancellationReason = cancellationReason;
        booking.cancellationNote = blankToNull(cancellationNote);
        booking.noShowAt = noShowAt;
        booking.noShowBy = noShowBy;
        booking.checkedInAt = checkedInAt;
        booking.checkedInBy = checkedInBy;
        booking.guestDocumentType = guestDocumentType;
        booking.guestDocumentNumber = blankToNull(guestDocumentNumber);
        booking.checkedOutAt = checkedOutAt;
        booking.checkedOutBy = checkedOutBy;
        booking.roomCondition = roomCondition;
        booking.departureNote = blankToNull(departureNote);
        return booking;
    }

    /** @return the next code of a property, such as {@code BKG-1001} for the first booking of property 1 */
    public static String nextCode(Long propertyId, int latestNumber) {
        return CODE_PREFIX + (Math.max(latestNumber, (int) (propertyId * 1000)) + 1);
    }

    /** @return the number of a booking code, or 0 when it is not a booking code */
    public static int numberOf(String code) {
        if (code == null || !code.startsWith(CODE_PREFIX)) return 0;
        try {
            return Integer.parseInt(code.substring(CODE_PREFIX.length()));
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    public LocalDate getCheckInDate() {
        return stay.checkInDate();
    }

    public LocalDate getCheckOutDate() {
        return stay.checkOutDate();
    }

    public Long getRoomId() {
        return stay.roomId();
    }

    public boolean holdsRoom() {
        return status.holdsRoom();
    }

    public boolean isEditable() {
        return status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED;
    }

    public boolean acceptsPayments() {
        return holdsRoom();
    }

    public BigDecimal balanceDue(BigDecimal paidAmount) {
        return totalAmount.subtract(paidAmount).max(BigDecimal.ZERO);
    }

    public PaymentStatus paymentStatus(BigDecimal paidAmount) {
        if (balanceDue(paidAmount).signum() == 0) return PaymentStatus.PAID;
        return paidAmount.signum() > 0 ? PaymentStatus.PARTIALLY_PAID : PaymentStatus.UNPAID;
    }

    public boolean canBeConfirmed() {
        return status == BookingStatus.PENDING;
    }

    public boolean canBeCancelled() {
        return isEditable();
    }

    public boolean canBeMarkedNoShow(LocalDate today) {
        return status == BookingStatus.CONFIRMED && !stay.checkInDate().isAfter(today);
    }

    public boolean canBeRestored(LocalDate today) {
        return status == BookingStatus.CANCELLED && !today.isAfter(stay.checkInDate());
    }

    public boolean canBeCheckedIn(LocalDate today) {
        return status == BookingStatus.CONFIRMED && !stay.checkInDate().isAfter(today) && today.isBefore(stay.checkOutDate());
    }

    public boolean canBeCheckedOut() {
        return status == BookingStatus.CHECKED_IN;
    }

    /** @return the statuses that the booking can move to today through a transition */
    public List<BookingStatus> allowedTransitions(LocalDate today) {
        var transitions = new ArrayList<BookingStatus>();
        if (canBeConfirmed()) transitions.add(BookingStatus.CONFIRMED);
        if (canBeCancelled()) transitions.add(BookingStatus.CANCELLED);
        if (canBeMarkedNoShow(today)) transitions.add(BookingStatus.NO_SHOW);
        if (canBeRestored(today)) transitions.add(BookingStatus.PENDING);
        return List.copyOf(transitions);
    }

    /** Changes the guest and the stay of a pending or confirmed booking. */
    public Booking update(GuestDetails guest, StayDetails stay, String guestRequest, BigDecimal totalAmount) {
        if (!isEditable()) throw new IllegalStateException("A %s booking cannot be edited".formatted(status.value()));
        applyDetails(guest, stay, guestRequest, totalAmount);
        version++;
        return this;
    }

    /** Takes a payment: the new version makes a concurrent payment fail instead of exceeding the balance. */
    public Booking acceptPayment() {
        if (!acceptsPayments()) throw new IllegalStateException("A %s booking does not accept payments".formatted(status.value()));
        version++;
        return this;
    }

    public Booking confirm(Instant at, Long by) {
        requireOperator(by);
        if (!canBeConfirmed()) throw new IllegalStateException("A %s booking cannot be confirmed".formatted(status.value()));
        status = BookingStatus.CONFIRMED;
        confirmedAt = at;
        confirmedBy = by;
        version++;
        return this;
    }

    public Booking cancel(CancellationReason reason, String note, Instant at, Long by) {
        requireOperator(by);
        if (reason == null) throw new IllegalArgumentException("A cancellation needs a reason");
        if (reason == CancellationReason.OTHER && (note == null || note.isBlank()))
            throw new IllegalArgumentException("The other cancellation reason needs a note");
        if (!canBeCancelled()) throw new IllegalStateException("A %s booking cannot be cancelled".formatted(status.value()));
        status = BookingStatus.CANCELLED;
        cancelledAt = at;
        cancelledBy = by;
        cancellationReason = reason;
        cancellationNote = blankToNull(note);
        version++;
        return this;
    }

    public Booking markNoShow(LocalDate today, Instant at, Long by) {
        requireOperator(by);
        if (!canBeMarkedNoShow(today)) throw new IllegalStateException("A %s booking cannot be marked as a no-show today".formatted(status.value()));
        status = BookingStatus.NO_SHOW;
        noShowAt = at;
        noShowBy = by;
        version++;
        return this;
    }

    /** Restores a cancelled booking to pending; it holds its room again. */
    public Booking restore(LocalDate today) {
        if (!canBeRestored(today)) throw new IllegalStateException("A %s booking cannot be restored today".formatted(status.value()));
        status = BookingStatus.PENDING;
        confirmedAt = null;
        confirmedBy = null;
        cancelledAt = null;
        cancelledBy = null;
        cancellationReason = null;
        cancellationNote = null;
        version++;
        return this;
    }

    public Booking checkIn(LocalDate today, DocumentType documentType, String documentNumber, boolean documentVerified, Instant at, Long by) {
        requireOperator(by);
        if (documentType == null) throw new IllegalArgumentException("The document type is required");
        if (documentNumber == null || documentNumber.isBlank()) throw new IllegalArgumentException("The document number is required");
        if (!documentVerified) throw new IllegalArgumentException("The identity of the guest must be verified");
        if (!canBeCheckedIn(today)) throw new IllegalStateException("A %s booking cannot be checked in today".formatted(status.value()));
        status = BookingStatus.CHECKED_IN;
        checkedInAt = at;
        checkedInBy = by;
        guestDocumentType = documentType;
        guestDocumentNumber = documentNumber.trim();
        version++;
        return this;
    }

    public Booking checkOut(BigDecimal balanceDue, RoomCondition condition, String note, Instant at, Long by) {
        requireOperator(by);
        if (condition == null) throw new IllegalArgumentException("The room condition is required");
        if (!canBeCheckedOut()) throw new IllegalStateException("A %s booking cannot be checked out".formatted(status.value()));
        if (balanceDue.signum() > 0) throw new IllegalStateException("A booking with a balance due cannot be checked out");
        status = BookingStatus.CHECKED_OUT;
        checkedOutAt = at;
        checkedOutBy = by;
        roomCondition = condition;
        departureNote = blankToNull(note);
        version++;
        return this;
    }

    /** Gives the saved booking its id, so the event of its creation names it. */
    public Booking assignId(Long id) {
        this.id = id;
        return this;
    }

    private void applyDetails(GuestDetails guest, StayDetails stay, String guestRequest, BigDecimal totalAmount) {
        if (guest == null) throw new IllegalArgumentException("The guest is required");
        if (stay == null) throw new IllegalArgumentException("The stay is required");
        if (totalAmount == null || totalAmount.signum() < 0) throw new IllegalArgumentException("The total amount cannot be negative");
        this.guest = guest;
        this.stay = stay;
        this.guestRequest = blankToNull(guestRequest);
        this.totalAmount = totalAmount;
    }

    private static void requireOperator(Long by) {
        if (by == null || by <= 0) throw new IllegalArgumentException("Operator id must be a positive number");
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
