package com.unou.application.usecase.travel;

import com.unou.application.dto.command.SaveTourContentCommand;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.SaveTourContentUseCase;
import com.unou.application.port.out.TourContentPort;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SaveTourContentService implements SaveTourContentUseCase {
    private final TourContentPort content;
    @Override public void execute(SaveTourContentCommand c) {
        long primaryCount = c.destinations().stream().filter(SaveTourContentCommand.DestinationItem::primary).count();
        if (!c.destinations().isEmpty() && primaryCount != 1) throw new ApplicationException("Exactly one tour destination must be primary");
        if (c.days().size() > 60) throw new ApplicationException("Tour itinerary is too long");
        if (c.days().stream().anyMatch(d -> d.dayNo() < 1 || d.dayNo() > 60 || d.title() == null || d.title().isBlank()))
            throw new ApplicationException("Invalid itinerary day");
        if (c.inclusions().stream().anyMatch(i -> !"INCLUDED".equals(i.kind()) && !"EXCLUDED".equals(i.kind())))
            throw new ApplicationException("Inclusion kind must be INCLUDED or EXCLUDED");
        content.save(c);
    }
}
