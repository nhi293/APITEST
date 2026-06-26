package com.apitester.validation;

import com.apitester.dto.request.SendRequestDto;
import com.apitester.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class RequestValidator {

    private static final Set<String> VALID_METHODS = Set.of("GET", "POST", "PUT", "DELETE");

    public void validateSendRequest(SendRequestDto request) {
        List<String> errors = new ArrayList<>();

        if (request.getMethod() == null || request.getMethod().isBlank()) {
            errors.add("HTTP method is required");
        } else if (!VALID_METHODS.contains(request.getMethod().toUpperCase())) {
            errors.add("Invalid HTTP method: " + request.getMethod() + ". Supported: GET, POST, PUT, DELETE");
        }

        if (request.getUrl() == null || request.getUrl().isBlank()) {
            errors.add("URL is required");
        } else if (!isValidUrl(request.getUrl())) {
            errors.add("Invalid URL format: " + request.getUrl());
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Request validation failed", errors);
        }
    }

    public boolean isValidUrl(String url) {
        try {
            URI uri = URI.create(url);
            return uri.getScheme() != null && (uri.getScheme().equals("http") || uri.getScheme().equals("https"));
        } catch (Exception e) {
            return false;
        }
    }
}
