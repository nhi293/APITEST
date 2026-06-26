package com.apitester.service;

import com.apitester.dto.response.RequestExecutionResponse;
import com.apitester.service.ai.OllamaAnalysisStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OllamaAnalysisStrategy Unit Tests")
class OllamaAnalysisStrategyTest {

    private OllamaAnalysisStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new OllamaAnalysisStrategy();
    }

    @Test
    @DisplayName("Should return true for canAnalyze when strategy is enabled")
    void testCanAnalyze_WhenEnabled() {
        // Arrange
        ReflectionTestUtils.setField(strategy, "enabled", true);
        RequestExecutionResponse response = RequestExecutionResponse.builder().statusCode(500).build();

        // Act & Assert
        assertThat(strategy.canAnalyze(response)).isTrue();
    }

    @Test
    @DisplayName("Should return false for canAnalyze when strategy is disabled")
    void testCanAnalyze_WhenDisabled() {
        // Arrange
        ReflectionTestUtils.setField(strategy, "enabled", false);
        RequestExecutionResponse response = RequestExecutionResponse.builder().statusCode(500).build();

        // Act & Assert
        assertThat(strategy.canAnalyze(response)).isFalse();
    }
}
