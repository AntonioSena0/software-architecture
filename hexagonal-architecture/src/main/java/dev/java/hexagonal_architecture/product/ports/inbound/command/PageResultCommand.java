package dev.java.hexagonal_architecture.product.ports.inbound.command;

import java.util.List;
import java.util.function.Function;

public record PageResultCommand<T>(

    List<T> content,
    int page,
    int size,
    long totalElements,
    int totalPages

) {

    public <R> PageResultCommand<R> map(Function<T, R> mapper){
        return new PageResultCommand<>(content.stream().map(mapper).toList(), page, size, totalElements, totalPages);
    }

}
