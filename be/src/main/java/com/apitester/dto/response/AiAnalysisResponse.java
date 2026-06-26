package com.apitester.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiAnalysisResponse {

    private String errorSummary;
    private List<String> possibleCauses;
    private List<String> suggestedFixes;
    private String severity;
    private String detailedExplanation;
}
