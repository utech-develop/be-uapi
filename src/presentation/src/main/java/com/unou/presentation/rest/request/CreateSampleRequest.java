package com.unou.presentation.rest.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateSampleRequest(
        @NotBlank @Size(max = 255) String name
) {
}
