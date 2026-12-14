package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.dto.command.SaveTourContentCommand;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.out.TourContentPort;
import com.unou.infrastructure.persistence.entity.travel.*;
import com.unou.infrastructure.persistence.entity.travel.enums.InclusionKind;
import com.unou.infrastructure.persistence.entity.travel.enums.TourStatus;
import com.unou.infrastructure.persistence.repository.travel.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;

@Component
@RequiredArgsConstructor
public class TourContentPersistenceAdapter implements TourContentPort {
    private final TourJpaRepository tours;
    private final TourDestinationJpaRepository destinations;
    private final DestinationJpaRepository destinationCatalog;
    private final TourImageJpaRepository images;
    private final TourDayJpaRepository days;
    private final TourStopJpaRepository stops;
    private final TourInclusionJpaRepository inclusions;

    @Override @Transactional
    public void save(SaveTourContentCommand c) {
        TourJpaEntity tour = tours.findById(c.tourId()).orElseThrow(() -> new ResourceNotFoundException("Tour not found"));
        if (tour.getStatus() != TourStatus.DRAFT && tour.getStatus() != TourStatus.REJECTED)
            throw new ApplicationException("Only draft or rejected tours can be edited");
        for (TourDayJpaEntity day : days.findByTour_Id(tour.getId())) stops.deleteAll(stops.findByTourDay_Id(day.getId()));
        days.deleteAll(days.findByTour_Id(tour.getId()));
        destinations.deleteAll(destinations.findByTour_Id(tour.getId()));
        images.deleteAll(images.findByTour_Id(tour.getId()));
        inclusions.deleteAll(inclusions.findByTour_Id(tour.getId()));

        var destinationRows = new ArrayList<TourDestinationJpaEntity>();
        for (var item : c.destinations()) {
            TourDestinationJpaEntity row = new TourDestinationJpaEntity(); row.setTour(tour);
            row.setDestination(destinationCatalog.findById(item.destinationId()).orElseThrow(() -> new ResourceNotFoundException("Destination not found")));
            row.setPrimary(item.primary()); row.setCreatedBy(c.actorUserId()); row.setUpdatedBy(c.actorUserId()); destinationRows.add(row);
        }
        destinations.saveAll(destinationRows);
        var imageRows = c.images().stream().map(item -> {
            TourImageJpaEntity row = new TourImageJpaEntity(); row.setTour(tour); row.setUrl(item.url()); row.setAlt(item.alt());
            row.setSortOrder(item.sortOrder()); row.setCreatedBy(c.actorUserId()); row.setUpdatedBy(c.actorUserId()); return row;
        }).toList();
        images.saveAll(imageRows);
        for (var item : c.days()) {
            TourDayJpaEntity day = new TourDayJpaEntity(); day.setTour(tour); day.setDayNo(item.dayNo()); day.setTitle(item.title());
            day.setCreatedBy(c.actorUserId()); day.setUpdatedBy(c.actorUserId());
            TourDayJpaEntity savedDay = days.save(day);
            var stopRows = item.stops().stream().map(s -> {
                TourStopJpaEntity row = new TourStopJpaEntity(); row.setTourDay(savedDay); row.setAtTime(s.atTime()); row.setTitle(s.title());
                row.setSortOrder(s.sortOrder()); row.setCreatedBy(c.actorUserId()); row.setUpdatedBy(c.actorUserId()); return row;
            }).toList();
            stops.saveAll(stopRows);
        }
        var inclusionRows = c.inclusions().stream().map(item -> {
            TourInclusionJpaEntity row = new TourInclusionJpaEntity(); row.setTour(tour); row.setKind(InclusionKind.valueOf(item.kind()));
            row.setContent(item.content()); row.setSortOrder(item.sortOrder()); row.setCreatedBy(c.actorUserId()); row.setUpdatedBy(c.actorUserId()); return row;
        }).toList();
        inclusions.saveAll(inclusionRows);
        tour.setUpdatedBy(c.actorUserId()); tours.save(tour);
    }
}
