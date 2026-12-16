package com.unou.presentation.rest.controller.travel.customer;

import com.unou.application.port.in.GetDestinationBySlugUseCase;
import com.unou.application.port.in.ListDestinationsUseCase;
import com.unou.application.dto.result.TravelResults.DestinationResult;
import com.unou.presentation.rest.response.travel.DestinationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/v1/destinations")
@RequiredArgsConstructor
public class DestinationController {
    private final ListDestinationsUseCase listDestinations;
    private final GetDestinationBySlugUseCase getDestination;

    @Operation(summary = "Xem danh sách điểm đến")
    @GetMapping
    public List<DestinationResponse> list() { return listDestinations.execute().stream().map(this::toResponse).toList(); }

    @Operation(summary = "Xem chi tiết điểm đến")
    @GetMapping("/{slug}")
    public DestinationResponse get(@PathVariable String slug) { return toResponse(getDestination.execute(slug)); }

    private DestinationResponse toResponse(DestinationResult destination) {
        return new DestinationResponse(destination.id(), destination.slug(), destination.name(), destination.region(),
                destination.province(), destination.intro(), destination.coverUrl(), destination.sortOrder(),
                destination.status(), destination.createdAt(), destination.updatedAt());
    }
}

