package com.apitester.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AiAnalyzeRequest {
    private RequestExecutionResponse response;
    private SendRequestDto request;

    public AiAnalyzeRequest() {}
    public AiAnalyzeRequest(RequestExecutionResponse response, SendRequestDto request) {
        this.response = response;
        this.request = request;
    }

    public RequestExecutionResponse getResponse() { return response; }
    public void setResponse(RequestExecutionResponse response) { this.response = response; }
    public SendRequestDto getRequest() { return request; }
    public void setRequest(SendRequestDto request) { this.request = request; }
}
