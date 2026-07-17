package edu.eci.arsw.testing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateOrderRequest(
        @NotBlank(message = "customerId es obligatorio") String customerId,
        @PositiveOrZero(message = "total no puede ser negativo") double total) {
}
