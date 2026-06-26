package com.apitester.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaveRequestDto {

    @NotBlank(message = "Request name is required")
    private String name;

    @NotBlank(message = "HTTP method is required")
    private String method;

    @NotBlank(message = "URL is required")
    private String url;

    private Map<String, String> headers;

    private String body;
}
