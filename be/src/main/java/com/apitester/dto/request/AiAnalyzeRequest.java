package com.apitester.dto.request;

import com.apitester.dto.response.RequestExecutionResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiAnalyzeRequest {

    private RequestExecutionResponse response;

    private SendRequestDto request;
}
