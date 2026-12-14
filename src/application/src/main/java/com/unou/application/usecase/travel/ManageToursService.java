package com.unou.application.usecase.travel;

import com.unou.application.dto.command.ReviewTourCommand;
import com.unou.application.dto.command.SaveDepartureCommand;
import com.unou.application.dto.command.SaveTourCommand;
import com.unou.application.dto.command.ChangeDepartureStatusCommand;
import com.unou.application.dto.result.TourDepartureResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.ManageToursUseCase;
import com.unou.application.port.out.TourManagementPort;
import com.unou.domain.model.travel.TourSummary;
import com.unou.application.dto.result.TravelResults.TourSummaryResult;
import com.unou.application.mapper.TravelResultMapper;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class ManageToursService implements ManageToursUseCase {
    private final TourManagementPort tours;
    @Override public TourSummaryResult save(SaveTourCommand c) {
        if (c.companyId() == null || c.actorUserId() == null || blank(c.slug()) || blank(c.title()) || blank(c.departFrom()) || c.durationDays() < 1 || c.durationNights() < 0)
            throw new ApplicationException("Tour company, owner, slug, title, departure city and valid duration are required");
        return TravelResultMapper.toResult(tours.save(c));
    }
    @Override public TourSummaryResult submit(Long id, Long actor) { return TravelResultMapper.toResult(tours.submit(id, actor)); }
    @Override public TourSummaryResult review(ReviewTourCommand c) {
        if (!c.approved() && blank(c.reviewNote())) throw new ApplicationException("A rejection reason is required");
        if (c.reviewerId() == null) throw new ApplicationException("Reviewer is required");
        return TravelResultMapper.toResult(tours.review(c));
    }
    @Override public TourDepartureResult saveDeparture(SaveDepartureCommand c) {
        if (c.departDate() == null || c.adultPrice() < 0 || (c.childPrice() != null && c.childPrice() < 0) || c.capacity() < 1)
            throw new ApplicationException("Invalid departure date, price or capacity");
        return tours.saveDeparture(c);
    }
    @Override public TourDepartureResult changeDepartureStatus(ChangeDepartureStatusCommand c) {
        if (!java.util.Set.of("OPEN", "CLOSED", "CANCELLED").contains(c.status())) throw new ApplicationException("Invalid departure status");
        return tours.changeDepartureStatus(c);
    }
    @Override public List<TourDepartureResult> listDepartures(Long tourId) { return tours.listDepartures(tourId); }
    private boolean blank(String s) { return s == null || s.isBlank(); }
}
