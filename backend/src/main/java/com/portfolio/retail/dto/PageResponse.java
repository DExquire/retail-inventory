package com.portfolio.retail.dto;

import org.springframework.data.domain.Page;
import java.util.List;

/** Lightweight, stable pagination envelope (decoupled from Spring's Page JSON). */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last
) {
    public static <T> PageResponse<T> of(Page<T> p) {
        return new PageResponse<>(
                p.getContent(), p.getNumber(), p.getSize(),
                p.getTotalElements(), p.getTotalPages(), p.isLast()
        );
    }
}
