package com.eventtix.dtos.location;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Value;

import java.io.Serializable;

@Data
public class CreateSeatedSectionRequest implements Serializable {
    @NotBlank(message = "Name is required")
    String name;
}