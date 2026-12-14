package com.unou.application.usecase.travel;

import com.unou.application.port.in.ListDestinationsUseCase;
import com.unou.application.port.out.TravelCatalogPort;
import com.unou.domain.model.travel.Destination;
import com.unou.application.dto.result.TravelResults.DestinationResult;
import com.unou.application.mapper.TravelResultMapper;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class ListDestinationsService implements ListDestinationsUseCase {
    private final TravelCatalogPort catalog;
    @Override public List<DestinationResult> execute() { return catalog.findPublishedDestinations().stream().map(TravelResultMapper::toResult).toList(); }
}
