package edu.eci.arsw.testing.controller;

import edu.eci.arsw.testing.dto.OrderResponse;
import edu.eci.arsw.testing.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.Instant;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {
    @Autowired MockMvc mockMvc;
    @MockitoBean OrderService service;

    @Test
    void shouldCreateOrder() throws Exception {
        when(service.createOrder(any())).thenReturn(order());
        mockMvc.perform(post("/orders").contentType(APPLICATION_JSON)
                .content("{\"customerId\":\"CUS-01\",\"total\":120000}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value("ORD-1"))
                .andExpect(jsonPath("$.customerId").value("CUS-01"))
                .andExpect(jsonPath("$.status").value("CREATED"));
    }

    @Test
    void shouldRejectInvalidRequest() throws Exception {
        mockMvc.perform(post("/orders").contentType(APPLICATION_JSON)
                .content("{\"customerId\":\"\",\"total\":-10}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void shouldGetOrderById() throws Exception {
        when(service.findById("ORD-1")).thenReturn(order());
        mockMvc.perform(get("/orders/ORD-1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("ORD-1"))
                .andExpect(jsonPath("$.customerId").value("CUS-01"))
                .andExpect(jsonPath("$.status").value("CREATED"));
    }

    private OrderResponse order() {
        return new OrderResponse("ORD-1", "CUS-01", 120_000, "CREATED", Instant.parse("2026-01-01T00:00:00Z"));
    }
}
