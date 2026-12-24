package com.unou.presentation.rest.request.organization;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CompanyVerificationDraftRequest(@Min(1) @Max(5) short currentStep, @NotNull JsonNode snapshot) {}
