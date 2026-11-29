package com.connect.safety.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.connect.safety.entity.Report;

public interface ReportRepository extends JpaRepository<Report, Long> {
}
