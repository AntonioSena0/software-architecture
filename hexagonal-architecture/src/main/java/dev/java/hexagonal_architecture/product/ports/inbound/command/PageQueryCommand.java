package dev.java.hexagonal_architecture.product.ports.inbound.command;

public record PageQueryCommand(

    int page,
    int size,
    String sortBy,
    boolean ascending

) {}
