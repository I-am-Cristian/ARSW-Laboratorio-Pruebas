package edu.eci.arsw.testing.service;

import edu.eci.arsw.testing.dto.CreateOrderRequest;
import edu.eci.arsw.testing.dto.OrderResponse;
import edu.eci.arsw.testing.model.Order;
import edu.eci.arsw.testing.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
public class OrderService {
    public static final double MAXIMUM_TOTAL = 5_000_000;
    private final OrderRepository repository;
    private final Clock clock;

    @Autowired
    public OrderService(OrderRepository repository) { this(repository, Clock.systemUTC()); }
    OrderService(OrderRepository repository, Clock clock) { this.repository = repository; this.clock = clock; }

    public OrderResponse createOrder(CreateOrderRequest request) {
        if (request.total() > MAXIMUM_TOTAL) {
            throw new IllegalArgumentException("El pedido supera el valor máximo permitido");
        }
        Order saved = repository.save(new Order("ORD-" + UUID.randomUUID(), request.customerId(),
                request.total(), "CREATED", Instant.now(clock)));
        return toResponse(saved);
    }

    public OrderResponse findById(String id) {
        return repository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(order.getId(), order.getCustomerId(), order.getTotal(),
                order.getStatus(), order.getCreatedAt());
    }
}
