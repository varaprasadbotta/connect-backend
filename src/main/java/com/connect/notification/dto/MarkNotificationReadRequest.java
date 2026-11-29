package com.connect.notification.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record MarkNotificationReadRequest(@NotNull @AssertTrue Boolean read) {
}
