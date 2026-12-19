package dev.java.clean_architecture.application.command;

public record PageQueryCommand(

    int page,
    int size,
    String sortBy,
    boolean ascending

) {}
