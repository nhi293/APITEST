package com.apitester.controller;

import com.apitester.dto.request.SendRequestDto;
import com.apitester.dto.response.ApiResponse;
import com.apitester.dto.response.RequestExecutionResponse;
import com.apitester.security.AuthenticatedUserService;
import com.apitester.service.HistoryService;
import com.apitester.service.executor.RequestExecutorService;
import com.apitester.validation.RequestValidator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/request")
@RequiredArgsConstructor
@Slf4j
public class RequestController {

    private final RequestExecutorService requestExecutorService;
    private final HistoryService historyService;
    private final RequestValidator requestValidator;
    private final AuthenticatedUserService authenticatedUserService;

    @PostMapping("/send")
    public ResponseEntity<ApiResponse<RequestExecutionResponse>> sendRequest(
            @Valid @RequestBody SendRequestDto request) {

        log.info("Executing {} request to: {}", request.getMethod(), request.getUrl());
        requestValidator.validateSendRequest(request);

        RequestExecutionResponse response = requestExecutorService.executeRequest(request);

        // Save to history using authenticated user
        try {
            Long userId = authenticatedUserService.getCurrentUserId();
            historyService.saveHistory(request, response, userId);
        } catch (Exception e) {
            log.warn("Failed to save request history: {}", e.getMessage());
        }

        return ResponseEntity.ok(ApiResponse.success("Request executed successfully", response));
    }
}
