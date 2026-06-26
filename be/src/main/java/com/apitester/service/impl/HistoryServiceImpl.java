package com.apitester.service.impl;

import com.apitester.dto.request.SendRequestDto;
import com.apitester.dto.response.HistoryResponse;
import com.apitester.dto.response.RequestExecutionResponse;
import com.apitester.entity.RequestHistory;
import com.apitester.mapper.RequestHistoryMapper;
import com.apitester.repository.RequestHistoryRepository;
import com.apitester.service.HistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class HistoryServiceImpl implements HistoryService {

    private final RequestHistoryRepository requestHistoryRepository;

    @Override
    public List<HistoryResponse> getHistory(Long userId) {
        log.debug("Fetching history for user: {}", userId);
        return requestHistoryRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(RequestHistoryMapper::toHistoryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteHistory(Long id) {
        log.info("Deleting history entry: {}", id);
        requestHistoryRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void clearHistory(Long userId) {
        log.info("Clearing all history for user: {}", userId);
        requestHistoryRepository.deleteByUserId(userId);
    }

    @Override
    public HistoryResponse saveHistory(SendRequestDto request, RequestExecutionResponse response, Long userId) {
        log.debug("Saving history for user: {}, method: {}, url: {}", userId, request.getMethod(), request.getUrl());
        RequestHistory entity = RequestHistoryMapper.toEntity(request, response, userId);
        RequestHistory saved = requestHistoryRepository.save(entity);
        return RequestHistoryMapper.toHistoryResponse(saved);
    }
}
