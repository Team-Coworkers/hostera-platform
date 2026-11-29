package com.teamcoworkers.hostera.platform.inventory.interfaces.rest;

import com.teamcoworkers.hostera.platform.inventory.application.commands.TransferStockCommand;
import com.teamcoworkers.hostera.platform.inventory.application.commandservices.StockTransferCommandService;
import com.teamcoworkers.hostera.platform.inventory.application.errors.InventoryError;
import com.teamcoworkers.hostera.platform.inventory.application.queries.GetAllStockTransfersByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.inventory.application.queryservices.StockTransferQueryService;
import com.teamcoworkers.hostera.platform.inventory.domain.model.aggregates.StockTransfer;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PropertyStockTransfersControllerTest {
    private static final String BODY = """
            {"inventoryItemId": 1, "fromLocationId": 1, "toLocationId": 3, "quantity": 10, "note": "Restock", "operator": "Rosa Perez"}
            """;

    @Mock private StockTransferCommandService commandService;
    @Mock private StockTransferQueryService queryService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PropertyStockTransfersController(commandService, queryService)).build();
    }

    private static StockTransfer transfer() {
        return StockTransfer.reconstitute(7L, 1L, "transfer-1", 1L, "Bath towels", 1L, "Housekeeping", 3L, "Floor 3 closet",
                new BigDecimal("10"), "units", "Restock", Instant.parse("2026-11-29T15:00:00Z"), "Rosa Perez");
    }

    @Test
    void transfersTheStockAndAnswersTheTransfer() throws Exception {
        when(commandService.handle(new TransferStockCommand(1L, 1L, 1L, 3L, new BigDecimal("10"), "Restock", "Rosa Perez")))
                .thenReturn(Result.success(transfer()));

        mockMvc.perform(post("/api/v1/properties/1/stock-transfers").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.reference").value("transfer-1"))
                .andExpect(jsonPath("$.fromLocationName").value("Housekeeping"))
                .andExpect(jsonPath("$.toLocationId").value(3))
                .andExpect(jsonPath("$.quantity").value(10));
    }

    @Test
    void answersInsufficientStockAsAProblemDetail() throws Exception {
        when(commandService.handle(any(TransferStockCommand.class))).thenReturn(Result.failure(InventoryError.INSUFFICIENT_STOCK));

        mockMvc.perform(post("/api/v1/properties/1/stock-transfers").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("InsufficientStock"))
                .andExpect(jsonPath("$.code").value("InsufficientStock"));
    }

    @Test
    void rejectsAQuantityThatIsNotPositiveBeforeTheService() throws Exception {
        mockMvc.perform(post("/api/v1/properties/1/stock-transfers").contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("\"quantity\": 10", "\"quantity\": -1")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(commandService);
    }

    @Test
    void listsTheTransfersOfTheProperty() throws Exception {
        when(queryService.handle(new GetAllStockTransfersByPropertyIdQuery(1L, null))).thenReturn(List.of(transfer()));

        mockMvc.perform(get("/api/v1/properties/1/stock-transfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].inventoryItemName").value("Bath towels"))
                .andExpect(jsonPath("$[0].unit").value("units"));
    }
}
