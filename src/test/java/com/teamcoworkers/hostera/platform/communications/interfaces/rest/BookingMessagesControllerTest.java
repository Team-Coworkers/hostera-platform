package com.teamcoworkers.hostera.platform.communications.interfaces.rest;

import com.teamcoworkers.hostera.platform.communications.application.commands.RecordGuestMessageCommand;
import com.teamcoworkers.hostera.platform.communications.application.commandservices.GuestMessageCommandService;
import com.teamcoworkers.hostera.platform.communications.application.errors.CommunicationError;
import com.teamcoworkers.hostera.platform.communications.application.queries.GetAllGuestMessagesByBookingIdQuery;
import com.teamcoworkers.hostera.platform.communications.application.queryservices.GuestMessageQueryService;
import com.teamcoworkers.hostera.platform.communications.domain.model.aggregates.GuestMessage;
import com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects.GuestStay;
import com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects.MessageLanguage;
import com.teamcoworkers.hostera.platform.communications.domain.model.valueobjects.MessageTemplate;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class BookingMessagesControllerTest {
    @Mock private GuestMessageCommandService commandService;
    @Mock private GuestMessageQueryService queryService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new BookingMessagesController(commandService, queryService)).build();
    }

    private static GuestMessage message() {
        var stay = new GuestStay(23L, 1L, "BKG-1071", "confirmed", "Adriana Torres", "adriana.torres@example.com", "es", "Cartagena 04",
                "201", LocalDate.of(2026, 12, 4), LocalDate.of(2026, 12, 6));
        return GuestMessage.compose(stay, MessageTemplate.BOOKING_CONFIRMATION, MessageLanguage.ES, Instant.parse("2026-11-29T15:00:00Z"), 4L);
    }

    @Test
    void recordsTheMessageAndAnswersIt() throws Exception {
        when(commandService.handle(new RecordGuestMessageCommand(23L, "booking-confirmation", "es", 4L))).thenReturn(Result.success(message()));

        mockMvc.perform(post("/api/v1/bookings/23/messages").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"template\": \"booking-confirmation\", \"language\": \"es\", \"recordedBy\": 4}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.template").value("booking-confirmation"))
                .andExpect(jsonPath("$.language").value("es"))
                .andExpect(jsonPath("$.recipient").value("adriana.torres@example.com"))
                .andExpect(jsonPath("$.status").value("recorded"));
    }

    @Test
    void answersATemplateThatDoesNotFitAsAProblemDetail() throws Exception {
        when(commandService.handle(any(RecordGuestMessageCommand.class))).thenReturn(Result.failure(CommunicationError.TEMPLATE_NOT_APPLICABLE));

        mockMvc.perform(post("/api/v1/bookings/23/messages").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"template\": \"booking-confirmation\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("TemplateNotApplicable"));
    }

    @Test
    void requiresATemplate() throws Exception {
        mockMvc.perform(post("/api/v1/bookings/23/messages").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(commandService);
    }

    @Test
    void listsTheMessagesOfTheBooking() throws Exception {
        when(queryService.handle(new GetAllGuestMessagesByBookingIdQuery(23L))).thenReturn(List.of(message()));

        mockMvc.perform(get("/api/v1/bookings/23/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].bookingCode").value("BKG-1071"))
                .andExpect(jsonPath("$[0].subject").value(org.hamcrest.Matchers.startsWith("Tu reserva BKG-1071 en Cartagena 04")));
    }
}
