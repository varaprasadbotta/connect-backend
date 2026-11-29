package com.connect.safety.dto;

import java.time.Instant;

public record ReportResponse(long id, String status, Instant createdAt) {
}
