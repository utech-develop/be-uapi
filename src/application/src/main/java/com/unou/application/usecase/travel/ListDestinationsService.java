package com.unou.application.usecase.travel;

import com.unou.application.port.in.ListDestinationsUseCase;
import com.unou.application.port.out.TravelCatalogPort;
import com.unou.domain.model.travel.Destination;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class ListDestinationsService implements ListDestinationsUseCase {
    private final TravelCatalogPort catalog;
    @Override public List<Destination> execute() { return catalog.findPublishedDestinations(); }
}
