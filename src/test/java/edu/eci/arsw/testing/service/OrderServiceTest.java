package edu.eci.arsw.testing.service;

import edu.eci.arsw.testing.dto.CreateOrderRequest;
import edu.eci.arsw.testing.dto.OrderResponse;
import edu.eci.arsw.testing.model.Order;
import edu.eci.arsw.testing.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderServiceTest {
    private OrderRepository repository;
    private OrderService service;
    private final Instant now = Instant.parse("2026-01-01T00:00:00Z");

    @BeforeEach
    void setUp() {
        repository = mock(OrderRepository.class);
        service = new OrderService(repository, Clock.fixed(now, ZoneOffset.UTC));
    }

    @Test
    void shouldCreateOrderWhenRequestIsValid() {
        when(repository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        OrderResponse response = service.createOrder(new CreateOrderRequest("CUS-01", 120_000));
        assertAll(() -> assertTrue(response.id().startsWith("ORD-")),
                () -> assertEquals("CUS-01", response.customerId()),
                () -> assertEquals(120_000, response.total()),
                () -> assertEquals("CREATED", response.status()),
                () -> assertEquals(now, response.createdAt()));
        verify(repository).save(any(Order.class));
    }

    @Test
    void shouldRejectOrderWhenTotalExceedsLimit() {
        var request = new CreateOrderRequest("CUS-01", 6_000_000);
        assertThrows(IllegalArgumentException.class, () -> service.createOrder(request));
        verify(repository, never()).save(any());
    }

    @Test
    void shouldFindExistingOrder() {
        when(repository.findById("ORD-1")).thenReturn(Optional.of(
                new Order("ORD-1", "CUS-01", 120_000, "CREATED", now)));
        OrderResponse response = service.findById("ORD-1");
        assertAll(() -> assertEquals("ORD-1", response.id()),
                () -> assertEquals("CUS-01", response.customerId()),
                () -> assertEquals("CREATED", response.status()));
    }

    @Test
    void shouldThrowWhenOrderDoesNotExist() {
        when(repository.findById("UNKNOWN")).thenReturn(Optional.empty());
        assertThrows(OrderNotFoundException.class, () -> service.findById("UNKNOWN"));
    }
}
