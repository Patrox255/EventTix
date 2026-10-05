package com.eventtix.generic;

import com.eventtix.generic.dtos.PageableResponse;
import org.springframework.data.domain.Page;

public class PageableHelper {
    public static <T>PageableResponse<T> toPageableResponse(Page<T> page) {
        return new PageableResponse<>(page.getTotalPages(), page.getTotalElements(), page.getContent());
    }
}
