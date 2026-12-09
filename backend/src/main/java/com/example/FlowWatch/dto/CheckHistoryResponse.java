
package com.example.FlowWatch.dto;

import com.example.FlowWatch.entity.CheckResult;

import java.time.Instant;

public record CheckHistoryResponse(
        Long id,
        Integer statusCode,
        Long responseTimeMs,
        boolean success,
        Integer status,
        String errorMessage,
        Instant checkedAt
) {
    public static CheckHistoryResponse from(CheckResult check) {
        return new CheckHistoryResponse(
                check.getId(),
                check.getStatusCode(),
                check.getResponseTimeMs(),
                check.isSuccess(),
                check.getStatusCode(),
                check.getErrorMessage(),
                check.getCheckedAt()
        );
    }
}
