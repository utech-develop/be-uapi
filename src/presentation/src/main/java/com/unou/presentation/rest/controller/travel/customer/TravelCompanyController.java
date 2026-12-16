package com.unou.presentation.rest.controller.travel.customer;

import com.unou.application.port.in.GetTravelCompanyProfileUseCase;
import com.unou.application.dto.result.TravelResults.TravelCompanyResult;
import com.unou.presentation.rest.response.travel.TravelCompanyProfileResponse;
import com.unou.presentation.rest.response.travel.TourSummaryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/v1/travel-companies")
@RequiredArgsConstructor
public class TravelCompanyController {
    private final GetTravelCompanyProfileUseCase profiles;
    @Operation(summary = "Xem hồ sơ công ty lữ hành")
    @GetMapping("/{slug}") public TravelCompanyProfileResponse get(@PathVariable String slug) {
        TravelCompanyResult c = profiles.execute(slug);
        var tourResponses = c.tours().stream().map(t -> new TourSummaryResponse(t.id(), t.slug(), t.title(), t.durationDays(), t.durationNights(),
                t.departFrom(), t.priceFrom(), t.nextDeparture(), t.categoryName(), t.companyId(), t.status())).toList();
        return new TravelCompanyProfileResponse(c.id(), c.slug(), c.name(), c.hotline(), c.email(), c.address(), c.logoUrl(), c.description(), tourResponses);
    }
}

