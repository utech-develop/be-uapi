package com.unou.application.port.out;

import com.unou.domain.model.travel.Destination;

import java.util.List;
import java.util.Optional;

/** Outbound catalog queries for public travel content. */
public interface TravelCatalogPort {
    List<Destination> findPublishedDestinations();
    Optional<Destination> findPublishedDestinationBySlug(String slug);
}
