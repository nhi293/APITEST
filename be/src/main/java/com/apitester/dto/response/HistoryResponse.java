package com.apitester.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoryResponse {

    private Long id;
    private String method;
    private String url;
    private Integer statusCode;
    private Long durationMs;
    private LocalDateTime createdAt;
    private String requestBody;
    private String responseBody;
    private String headers;
    private String responseHeaders;
}
