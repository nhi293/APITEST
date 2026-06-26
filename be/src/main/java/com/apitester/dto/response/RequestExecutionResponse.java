package com.apitester.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestExecutionResponse {

    private Integer statusCode;
    private String responseBody;
    private Map<String, String> responseHeaders;
    private Long durationMs;
    private String method;
    private String url;
}
