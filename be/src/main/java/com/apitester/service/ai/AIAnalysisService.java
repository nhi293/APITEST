package com.apitester.service.ai;

import com.apitester.dto.request.SendRequestDto;
import com.apitester.dto.response.AiAnalysisResponse;
import com.apitester.dto.response.RequestExecutionResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIAnalysisService {

    private final List<AnalysisStrategy> strategies;

    public AiAnalysisResponse analyzeResponse(RequestExecutionResponse response, SendRequestDto request) {
        log.info("Analyzing response for {} {} - Status: {}",
                response.getMethod(), response.getUrl(), response.getStatusCode());

        for (AnalysisStrategy strategy : strategies) {
            if (strategy.canAnalyze(response)) {
                try {
                    log.debug("Using analysis strategy: {}", strategy.getClass().getSimpleName());
                    return strategy.analyze(response, request);
                } catch (Exception e) {
                    log.warn("Analysis strategy {} failed to process response, attempting next available strategy. Error: {}",
                            strategy.getClass().getSimpleName(), e.getMessage());
                }
            }
        }

        // Fallback if no strategy matches (shouldn't happen with RuleBasedAnalysisStrategy)
        return AiAnalysisResponse.builder()
                .errorSummary("Unable to analyze response")
                .possibleCauses(List.of("No analysis strategy available"))
                .suggestedFixes(List.of("Check the response manually"))
                .severity("INFO")
                .detailedExplanation("No analysis strategy was able to process this response.")
                .build();
    }
}
