package com.unou.application.port.out;

import com.unou.application.dto.command.ReviewTourCommand;
import com.unou.application.dto.command.SaveDepartureCommand;
import com.unou.application.dto.command.SaveTourCommand;
import com.unou.application.dto.command.ChangeDepartureStatusCommand;
import com.unou.application.dto.result.TourDepartureResult;
import com.unou.domain.model.travel.TourSummary;
import java.util.List;

public interface TourManagementPort {
    TourSummary save(SaveTourCommand command);
    TourSummary submit(Long tourId, Long actorUserId);
    TourSummary review(ReviewTourCommand command);
    TourDepartureResult saveDeparture(SaveDepartureCommand command);
    TourDepartureResult changeDepartureStatus(ChangeDepartureStatusCommand command);
    List<TourDepartureResult> listDepartures(Long tourId);
}
