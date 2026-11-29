package com.connect.safety.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.connect.common.auth.CurrentUser;
import com.connect.safety.dto.CreateReportRequest;
import com.connect.safety.dto.ReportResponse;
import com.connect.safety.service.BlockService;
import com.connect.safety.service.ReportService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1")
public class SafetyController {

    private final BlockService blocks;
    private final ReportService reports;

    public SafetyController(BlockService blocks, ReportService reports) {
        this.blocks = blocks;
        this.reports = reports;
    }

    @PostMapping("/users/{userId}/block")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void block(@CurrentUser long actorId, @PathVariable @Positive long userId) {
        blocks.block(actorId, userId);
    }

    @DeleteMapping("/users/{userId}/block")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unblock(@CurrentUser long actorId, @PathVariable @Positive long userId) {
        blocks.unblock(actorId, userId);
    }

    @PostMapping(path = "/reports", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ReportResponse report(@CurrentUser long actorId, @Valid @RequestBody CreateReportRequest request) {
        return reports.submit(actorId, request);
    }
}
