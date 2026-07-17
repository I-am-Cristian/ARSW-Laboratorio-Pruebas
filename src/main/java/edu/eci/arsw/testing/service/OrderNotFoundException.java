package edu.eci.arsw.testing.service;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String id) { super("Pedido no encontrado: " + id); }
}
