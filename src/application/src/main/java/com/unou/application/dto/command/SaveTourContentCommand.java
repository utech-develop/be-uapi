package com.unou.application.dto.command;

import java.time.LocalTime;
import java.util.List;

public record SaveTourContentCommand(Long tourId, List<DestinationItem> destinations, List<ImageItem> images,
                                     List<DayItem> days, List<InclusionItem> inclusions, Long actorUserId) {
    public record DestinationItem(Long destinationId, boolean primary) {}
    public record ImageItem(Long fileId, String alt, short sortOrder) {}
    public record DayItem(short dayNo, String title, List<StopItem> stops) {}
    public record StopItem(LocalTime atTime, String title, short sortOrder) {}
    public record InclusionItem(String kind, String content, short sortOrder) {}
}
