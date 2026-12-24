package com.unou.application.usecase.travel;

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
        if (c.companyId() == null || c.actorUserId() == null || c.categoryId() == null || blank(c.slug()) || blank(c.title())
                || c.title().trim().length() < 10 || c.title().trim().length() > 120 || blank(c.departFrom())
                || blank(c.cancelPolicy()) || c.durationDays() < 1 || c.durationDays() > 30 || c.durationNights() < 0 || c.durationNights() > c.durationDays())
            throw new ApplicationException("Thiếu thông tin bắt buộc của tour hoặc giá trị không hợp lệ.");
        return TravelResultMapper.toResult(tours.save(c));
    }
    @Override public TourSummaryResult publish(Long id, Long actor) { return TravelResultMapper.toResult(tours.publish(id, actor)); }
    @Override public TourSummaryResult hide(Long id, Long actor) { return TravelResultMapper.toResult(tours.hide(id, actor)); }
    @Override public TourSummaryResult show(Long id, Long actor) { return TravelResultMapper.toResult(tours.show(id, actor)); }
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
