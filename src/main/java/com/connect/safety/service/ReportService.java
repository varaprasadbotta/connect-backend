package com.connect.safety.service;

import java.time.Clock;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.connect.common.exception.ResourceNotFoundException;
import com.connect.post.repository.PostRepository;
import com.connect.safety.dto.CreateReportRequest;
import com.connect.safety.dto.ReportResponse;
import com.connect.safety.entity.Report;
import com.connect.safety.repository.ReportRepository;
import com.connect.user.repository.UserRepository;

@Service
public class ReportService {

    private final ReportRepository reports;
    private final PostRepository posts;
    private final UserRepository users;
    private final Clock clock;

    public ReportService(ReportRepository reports, PostRepository posts, UserRepository users, Clock clock) {
        this.reports = reports;
        this.posts = posts;
        this.users = users;
        this.clock = clock;
    }

    @Transactional
    public ReportResponse submit(long actorId, CreateReportRequest request) {
        switch (request.targetType()) {
            case POST -> posts.lockById(request.targetId())
                    .orElseThrow(() -> new ResourceNotFoundException("Post not found."));
            case USER -> {
                if (!users.existsById(request.targetId())) {
                    throw new ResourceNotFoundException("User not found.");
                }
            }
        }
        Report report = reports.save(new Report(users.getReferenceById(actorId), request.targetType(),
                request.targetId(), request.reason(), clock.instant().truncatedTo(ChronoUnit.MICROS)));
        return new ReportResponse(report.getId(), report.getStatus(), report.getCreatedAt());
    }
}
