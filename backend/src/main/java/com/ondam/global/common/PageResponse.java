package com.ondam.global.common;

import java.util.List;
import org.springframework.data.domain.Page;

/** 목록 API 공통 응답. Spring의 Page를 그대로 내보내지 않고 화면이 쓰는 칸만 담는다. */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
