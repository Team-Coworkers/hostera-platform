package com.teamcoworkers.hostera.platform.overview.interfaces.rest;

import com.teamcoworkers.hostera.platform.overview.application.errors.OverviewError;
import com.teamcoworkers.hostera.platform.overview.application.queries.GetPropertyOverviewQuery;
import com.teamcoworkers.hostera.platform.overview.application.queryservices.OverviewQueryService;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.PaymentFact;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.RoomFact;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.ReportingPeriod;
import com.teamcoworkers.hostera.platform.overview.domain.services.PropertyOverviewCalculator;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PropertyOverviewControllerTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 29);

    @Mock private OverviewQueryService queryService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PropertyOverviewController(queryService)).build();
    }

    @Test
    void answersTheOverviewOfThePeriod() throws Exception {
        var overview = PropertyOverviewCalculator.calculate(1L, "Cartagena 04", "PEN", new ReportingPeriod(TODAY.minusDays(6), TODAY), TODAY,
                List.of(new RoomFact(1L, "201", "occupied")), List.of(), List.of(new PaymentFact(9L, 1L, new BigDecimal("390"))));
        when(queryService.handle(new GetPropertyOverviewQuery(1L, TODAY.minusDays(6), TODAY))).thenReturn(Result.success(overview));

        mockMvc.perform(get("/api/v1/properties/1/overview").param("from", "2026-11-23").param("to", "2026-11-29"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propertyName").value("Cartagena 04"))
                .andExpect(jsonPath("$.from").value("2026-11-23"))
                .andExpect(jsonPath("$.revenue.total").value(390.0))
                .andExpect(jsonPath("$.revenue.byRoom[0].roomNumber").value("201"))
                .andExpect(jsonPath("$.occupancy.nights").value(7))
                .andExpect(jsonPath("$.roomsByStatus[2].status").value("occupied"))
                .andExpect(jsonPath("$.roomsByStatus[2].count").value(1));
    }

    @Test
    void answersAnInvalidPeriodAsAProblemDetail() throws Exception {
        when(queryService.handle(any(GetPropertyOverviewQuery.class))).thenReturn(Result.failure(OverviewError.INVALID_PERIOD));

        mockMvc.perform(get("/api/v1/properties/1/overview").param("from", "2026-11-29").param("to", "2026-11-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("InvalidPeriod"));
    }
}
