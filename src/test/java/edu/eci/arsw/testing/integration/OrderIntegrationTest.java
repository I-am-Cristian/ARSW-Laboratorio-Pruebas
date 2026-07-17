package edu.eci.arsw.testing.integration;

import edu.eci.arsw.testing.dto.CreateOrderRequest;
import edu.eci.arsw.testing.dto.OrderResponse;
import edu.eci.arsw.testing.repository.OrderRepository;
import edu.eci.arsw.testing.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OrderIntegrationTest {
    @Autowired OrderService service;
    @Autowired OrderRepository repository;
    @BeforeEach void cleanDatabase() { repository.deleteAll(); }

    @Test
    void shouldCreateAndFindOrder() {
        OrderResponse created = service.createOrder(new CreateOrderRequest("CUS-99", 250_000));
        OrderResponse found = service.findById(created.id());
        assertAll(() -> assertEquals(created.id(), found.id()),
                () -> assertEquals("CUS-99", found.customerId()),
                () -> assertEquals(250_000, found.total()),
                () -> assertEquals("CREATED", found.status()));
    }
}
