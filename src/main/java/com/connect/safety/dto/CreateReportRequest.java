package com.connect.safety.dto;

import com.connect.safety.entity.ReportTargetType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateReportRequest(@NotNull ReportTargetType targetType, @NotNull @Positive Long targetId,
        @NotBlank @Size(max = 500) String reason) {

    public CreateReportRequest {
        reason = reason == null ? null : reason.strip();
    }
}
