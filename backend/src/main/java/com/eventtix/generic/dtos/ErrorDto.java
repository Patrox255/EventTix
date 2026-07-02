package com.eventtix.generic.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class ErrorDto {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String error;
    private Map<String, List<String>> errors;

    public ErrorDto(String error) {
        this.error = error;
    }
}
