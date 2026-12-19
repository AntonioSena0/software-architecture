package dev.java.load_balanced_app.application.command;

public record PageQueryCommand(

    int page,
    int size,
    String sortBy,
    boolean ascending

) {}
