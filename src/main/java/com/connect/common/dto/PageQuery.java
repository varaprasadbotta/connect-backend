package com.connect.common.dto;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record PageQuery(@Min(0) Integer page, @Min(1) @Max(100) Integer size) {

    public Pageable pageable() {
        return PageRequest.of(page == null ? 0 : page, size == null ? 20 : size);
    }
}
