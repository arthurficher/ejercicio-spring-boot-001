package com.sodep.ejercicio_spring_001.exception;

public class ApiException extends RuntimeException {
    private final String hint;

    public ApiException(String message, String hint) {
        super(message);
        this.hint = hint;
    }

    public String getHint() {
        return hint;
    }
}