package com.unou.presentation.rest.request.organization;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import java.util.List;

public record CompanyVerificationSubmitRequest(@NotNull JsonNode snapshot, @NotNull Boolean confirmed,
                                               @NotEmpty List<@Valid Document> documents) {
    public record Document(@NotNull @Pattern(regexp="BUSINESS_REG|TRAVEL_LICENSE|REP_ID|OTHER") String kind,
                           @Positive long fileId, @Size(max=50) String docNo) {}
}
