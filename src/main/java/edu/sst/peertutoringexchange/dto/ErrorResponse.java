package edu.sst.peertutoringexchange.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public record ErrorResponse(
        int status,
        String message,
        String path,
        Map<String, String> errors
) {
    public ErrorResponse {
        errors = errors == null ? Map.of() : new LinkedHashMap<>(errors);
    }
}