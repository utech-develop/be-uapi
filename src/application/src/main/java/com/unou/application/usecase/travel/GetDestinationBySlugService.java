package com.unou.application.usecase.travel;

import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.GetDestinationBySlugUseCase;
import com.unou.application.port.out.TravelCatalogPort;
import com.unou.domain.model.travel.Destination;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetDestinationBySlugService implements GetDestinationBySlugUseCase {
    private final TravelCatalogPort catalog;
    @Override public Destination execute(String slug) {
        return catalog.findPublishedDestinationBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found: " + slug));
    }
}
