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
public class SavedRequestResponse {

    private Long id;
    private String name;
    private String method;
    private String url;
    private Map<String, String> headers;
    private String body;
}
