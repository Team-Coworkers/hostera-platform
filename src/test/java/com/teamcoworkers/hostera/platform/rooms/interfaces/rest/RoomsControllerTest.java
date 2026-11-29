package com.teamcoworkers.hostera.platform.rooms.interfaces.rest;

import com.teamcoworkers.hostera.platform.rooms.application.commandservices.RoomCommandService;
import com.teamcoworkers.hostera.platform.rooms.application.commandservices.StatusPeriodCommandService;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetRoomByIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queryservices.RoomQueryService;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.Room;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RoomsControllerTest {
    @Mock private RoomCommandService commandService;
    @Mock private RoomQueryService queryService;
    @Mock private StatusPeriodCommandService statusPeriodCommandService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new RoomsController(commandService, queryService, statusPeriodCommandService))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void returnsTheRoomWithoutAStatusOfItsOwn() throws Exception {
        when(queryService.handle(any(GetRoomByIdQuery.class))).thenReturn(Optional.of(Room.reconstitute(1L, 1L, "201", 1L, 2)));

        mockMvc.perform(get("/api/v1/rooms/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value("201"))
                .andExpect(jsonPath("$.status").doesNotExist());
    }

    @Test
    void aMissingRoomAnswersRoomNotFound() throws Exception {
        when(queryService.handle(any(GetRoomByIdQuery.class))).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/rooms/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("RoomNotFound"));
    }

    @Test
    void anUnknownStatusAnswersInvalidInput() throws Exception {
        mockMvc.perform(put("/api/v1/rooms/1/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"flooded\",\"startDate\":\"2026-12-01\",\"endDate\":\"2026-12-02\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("InvalidInput"));
        verifyNoInteractions(statusPeriodCommandService);
    }
}
