package com.unou.application.port.in;

import com.unou.application.dto.command.SaveDepartureCommand;
import com.unou.application.dto.command.SaveTourCommand;
import com.unou.application.dto.command.ChangeDepartureStatusCommand;
import com.unou.application.dto.result.TourDepartureResult;
import com.unou.application.dto.result.TravelResults.TourSummaryResult;
import java.util.List;

public interface ManageToursUseCase {
    TourSummaryResult save(SaveTourCommand command);
    TourSummaryResult publish(Long tourId, Long actorUserId);
    TourSummaryResult hide(Long tourId, Long actorUserId);
    TourSummaryResult show(Long tourId, Long actorUserId);
    TourDepartureResult saveDeparture(SaveDepartureCommand command);
    TourDepartureResult changeDepartureStatus(ChangeDepartureStatusCommand command);
    List<TourDepartureResult> listDepartures(Long tourId);
}
