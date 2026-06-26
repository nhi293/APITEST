package com.apitester.service.ai;

import com.apitester.dto.request.SendRequestDto;
import com.apitester.dto.response.AiAnalysisResponse;
import com.apitester.dto.response.RequestExecutionResponse;

/**
 * Strategy interface for analyzing API responses.
 * Extensible for future LLM-based implementations.
 */
public interface AnalysisStrategy {

    /**
     * Determines if this strategy can analyze the given response.
     */
    boolean canAnalyze(RequestExecutionResponse response);

    /**
     * Analyzes the response and returns an AI analysis result.
     */
    AiAnalysisResponse analyze(RequestExecutionResponse response, SendRequestDto request);
}
