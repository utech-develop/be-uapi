package com.unou.presentation.rest.request.travel;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;
import java.util.List;

public record SaveTourContentRequest(@NotNull List<@Valid DestinationItem> destinations,
                                     @NotNull List<@Valid ImageItem> images,
                                     @NotNull List<@Valid DayItem> days,
                                     @NotNull List<@Valid InclusionItem> inclusions,
                                     @NotNull Long actorUserId) {
    public record DestinationItem(@NotNull Long destinationId, boolean primary) {}
    public record ImageItem(@NotBlank @Size(max = 500) String url, @Size(max = 250) String alt, short sortOrder) {}
    public record DayItem(@PositiveOrZero short dayNo, @NotBlank @Size(max = 200) String title,
                          @NotNull List<@Valid StopItem> stops) {}
    public record StopItem(LocalTime atTime, @NotBlank @Size(max = 250) String title, short sortOrder) {}
    public record InclusionItem(@NotBlank String kind, @NotBlank @Size(max = 300) String content, short sortOrder) {}
}
