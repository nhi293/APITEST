package com.apitester.controller;

import com.apitester.dto.request.AiAnalyzeRequest;
import com.apitester.dto.response.AiAnalysisResponse;
import com.apitester.dto.response.ApiResponse;
import com.apitester.service.ai.AIAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Slf4j
public class AiController {

    private final AIAnalysisService aiAnalysisService;

    @PostMapping("/analyze")
    public ResponseEntity<ApiResponse<AiAnalysisResponse>> analyze(@RequestBody AiAnalyzeRequest request) {
        log.info("AI analysis requested for {} {}", request.getResponse().getMethod(), request.getResponse().getUrl());
        AiAnalysisResponse analysis = aiAnalysisService.analyzeResponse(request.getResponse(), request.getRequest());
        return ResponseEntity.ok(ApiResponse.success("Analysis complete", analysis));
    }
}
