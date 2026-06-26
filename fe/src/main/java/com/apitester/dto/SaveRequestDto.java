package com.apitester.dto;

import java.util.Map;

public class SaveRequestDto {
    private String name;
    private String method;
    private String url;
    private Map<String, String> headers;
    private String body;
    public SaveRequestDto() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public Map<String, String> getHeaders() { return headers; }
    public void setHeaders(Map<String, String> headers) { this.headers = headers; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
}
