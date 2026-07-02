package com.eventtix.generic.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PageableResponse<T> {
    private Integer totalPages;
    private Long totalElements;
    private List<T> content;
}
