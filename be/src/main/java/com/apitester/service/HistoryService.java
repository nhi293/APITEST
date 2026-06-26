package com.apitester.service;

import com.apitester.dto.request.SendRequestDto;
import com.apitester.dto.response.HistoryResponse;
import com.apitester.dto.response.RequestExecutionResponse;

import java.util.List;

public interface HistoryService {
    List<HistoryResponse> getHistory(Long userId);
    void deleteHistory(Long id);
    void clearHistory(Long userId);
    HistoryResponse saveHistory(SendRequestDto request, RequestExecutionResponse response, Long userId);
}
