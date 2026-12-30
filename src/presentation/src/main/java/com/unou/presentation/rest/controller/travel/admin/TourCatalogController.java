package com.unou.presentation.rest.controller.travel.admin;

import com.unou.application.dto.query.TourSearchQuery;
import com.unou.application.dto.result.PageResult;
import com.unou.application.port.in.SearchToursUseCase;
import com.unou.application.dto.result.TravelResults.TourSummaryResult;
import com.unou.presentation.rest.response.travel.TourSummaryResponse;
import com.unou.application.port.in.ManageToursUseCase;
import com.unou.application.dto.command.SaveTourCommand;
import com.unou.application.dto.command.ReviewTourCommand;
import com.unou.application.dto.command.SaveDepartureCommand;
import com.unou.application.dto.result.TourDepartureResult;
import com.unou.presentation.rest.request.travel.SaveTourRequest;
import com.unou.presentation.rest.request.travel.ReviewTourRequest;
import com.unou.presentation.rest.request.travel.SaveDepartureRequest;
import com.unou.presentation.rest.response.travel.TourDepartureResponse;
import com.unou.application.port.in.GetTourDetailUseCase;
import com.unou.application.dto.result.TourDetailResult;
import com.unou.presentation.rest.response.travel.TourDetailResponse;
import com.unou.application.port.in.CreateEventUseCase;
import com.unou.application.port.in.ListEventsUseCase;
import com.unou.application.dto.command.CreateEventCommand;
import com.unou.presentation.rest.request.travel.CreateDepartureEventRequest;
import com.unou.presentation.rest.response.travel.TravelEventResponse;
import com.unou.presentation.rest.response.travel.DepartureEventResponse;
import com.unou.presentation.rest.response.travel.CompanyTourResponse;
import com.unou.presentation.rest.response.travel.CompanyTourDetailResponse;
import java.time.ZoneId;
import com.unou.application.port.in.SaveTourContentUseCase;
import com.unou.application.dto.command.SaveTourContentCommand;
import com.unou.presentation.rest.request.travel.SaveTourContentRequest;
import com.unou.presentation.rest.request.travel.ChangeDepartureStatusRequest;
import com.unou.application.dto.command.ChangeDepartureStatusCommand;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/v1/tours")
@RequiredArgsConstructor
public class TourCatalogController {
    private final SearchToursUseCase searchTours;
    private final ManageToursUseCase manageTours;
    private final SaveTourContentUseCase saveTourContent;
    private final GetTourDetailUseCase getTourDetail;
    private final CreateEventUseCase createEvent;
    private final ListEventsUseCase listEvents;

    @Operation(summary = "Danh sÃ¡ch tour cá»§a doanh nghiá»‡p")
    @GetMapping("/companies/{companyId}")
    public java.util.List<CompanyTourResponse> companyTours(@PathVariable Long companyId) {
        return searchTours.forCompany(companyId).stream().map(CompanyTourResponse::from).toList();
    }

    @Operation(summary = "Táº¡o Ä‘oÃ n tá»« lá»‹ch khá»Ÿi hÃ nh")
    @PostMapping("/{tourId}/companies/{companyId}/departures/{departureId}/event")
    public DepartureEventResponse createDepartureEvent(@PathVariable Long tourId, @PathVariable Long companyId,
            @PathVariable Long departureId, @Valid @RequestBody CreateDepartureEventRequest request) {
        var tour = searchTours.forCompany(companyId).stream().filter(row -> row.id().equals(tourId)).findFirst()
                .orElseThrow(() -> new com.unou.application.exception.ResourceNotFoundException("Tour not found"));
        var departure = manageTours.listDepartures(tourId).stream().filter(row -> row.id().equals(departureId)).findFirst()
                .orElseThrow(() -> new com.unou.application.exception.ResourceNotFoundException("Departure not found"));
        var existing = listEvents.byCompany(companyId).stream().filter(event -> departureId.equals(event.departureId())).findFirst();
        var event = existing.orElseGet(() -> {
            var start = departure.departDate().atStartOfDay(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant();
            return createEvent.execute(new CreateEventCommand(companyId, request.actorUserId(),
                    tour.title() + " - " + departure.departDate(), "TOUR", departureId, start,
                    start.plusSeconds(Math.max(1, tour.durationDays()) * 86400L), tour.departFrom(), null, null, null));
        });
        return new DepartureEventResponse(departure.id(), tourId, departure.departDate(), departure.adultPrice(),
                departure.childPrice(), departure.capacity(), departure.seatsHeld(), departure.status(), event.code());
    }

    @Operation(summary = "TÃ¬m vÃ  lá»c tour")
    @GetMapping
    public PageResult<TourSummaryResponse> search(@RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long destinationId, @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Short minDays, @RequestParam(required = false) Short maxDays,
            @RequestParam(required = false) Long minPrice, @RequestParam(required = false) Long maxPrice,
            @RequestParam(required = false) Integer month, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size, @RequestParam(defaultValue = "nextDeparture") String sort) {
        var result = searchTours.execute(new TourSearchQuery(keyword, destinationId, categoryId, minDays, maxDays,
                minPrice, maxPrice, month, page, size, sort));
        return new PageResult<>(result.items().stream().map(this::toResponse).toList(), result.page(), result.size(), result.totalItems(), result.totalPages());
    }

    private TourSummaryResponse toResponse(TourSummaryResult t) {
        return new TourSummaryResponse(t.id(), t.slug(), t.title(), t.durationDays(), t.durationNights(), t.departFrom(),
                t.priceFrom(), t.nextDeparture(), t.categoryName(), t.companyId(), t.status());
    }

    @Operation(summary = "Xem chi tiáº¿t tour")
    @GetMapping("/{slug}")
    public TourDetailResponse detail(@PathVariable String slug) {
        return toDetailResponse(getTourDetail.execute(slug));
    }

    @Operation(summary = "Xem chi tiáº¿t tour cá»§a doanh nghiá»‡p")
    @GetMapping("/companies/{companyId}/{slug}")
    public CompanyTourDetailResponse companyDetail(@PathVariable Long companyId, @PathVariable String slug) {
        var detail = getTourDetail.executeForCompany(companyId, slug);
        var summary = searchTours.forCompany(companyId).stream().filter(row -> row.id().equals(detail.tour().id()))
                .findFirst().orElseThrow(() -> new com.unou.application.exception.ResourceNotFoundException("Tour not found"));
        return new CompanyTourDetailResponse(CompanyTourResponse.from(summary), detail.transport(), detail.cancelPolicy(),
                detail.destinations().stream().map(d -> new TourDetailResponse.Destination(d.id(), d.slug(), d.name(), d.primary())).toList(),
                detail.images().stream().map(i -> new TourDetailResponse.Image(i.url(), i.alt(), i.sortOrder())).toList(),
                detail.itinerary().stream().map(d -> new TourDetailResponse.Day(d.dayNo(), d.title(), d.stops().stream()
                        .map(s -> new TourDetailResponse.Stop(s.atTime(), s.title(), s.sortOrder())).toList())).toList(),
                detail.inclusions().stream().map(i -> new TourDetailResponse.Inclusion(i.kind(), i.content(), i.sortOrder())).toList(),
                detail.departures().stream().map(d -> new TourDetailResponse.Departure(d.id(), d.date(), d.adultPrice(), d.childPrice(), d.capacity(), d.seatsHeld(), d.status())).toList());
    }

    private TourDetailResponse toDetailResponse(TourDetailResult detail) {
        return new TourDetailResponse(toResponse(detail.tour()), detail.transport(), detail.cancelPolicy(),
                detail.destinations().stream().map(d -> new TourDetailResponse.Destination(d.id(), d.slug(), d.name(), d.primary())).toList(),
                detail.images().stream().map(i -> new TourDetailResponse.Image(i.url(), i.alt(), i.sortOrder())).toList(),
                detail.itinerary().stream().map(d -> new TourDetailResponse.Day(d.dayNo(), d.title(), d.stops().stream()
                        .map(s -> new TourDetailResponse.Stop(s.atTime(), s.title(), s.sortOrder())).toList())).toList(),
                detail.inclusions().stream().map(i -> new TourDetailResponse.Inclusion(i.kind(), i.content(), i.sortOrder())).toList(),
                detail.departures().stream().map(d -> new TourDetailResponse.Departure(d.id(), d.date(), d.adultPrice(), d.childPrice(), d.capacity(), d.seatsHeld(), d.status())).toList());
    }

    @Operation(summary = "Táº¡o tour nhÃ¡p")
    @PostMapping("/companies/{companyId}")
    public ResponseEntity<TourSummaryResponse> create(@PathVariable Long companyId, @Valid @RequestBody SaveTourRequest r) {
        var tour = manageTours.save(new SaveTourCommand(null, companyId, r.categoryId(), r.slug(), r.title(), r.durationDays(),
                r.durationNights(), r.departFrom(), r.transport(), r.cancelPolicy(), r.description(), r.actorUserId(), r.code(), r.summary(), r.meetingPoint(), r.saleMode(), r.privateMinPax(), r.privateRefPrice()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(tour));
    }

    @Operation(summary = "Cáº­p nháº­t tour nhÃ¡p")
    @PutMapping("/{tourId}/companies/{companyId}")
    public TourSummaryResponse update(@PathVariable Long tourId, @PathVariable Long companyId, @Valid @RequestBody SaveTourRequest r) {
        return toResponse(manageTours.save(new SaveTourCommand(tourId, companyId, r.categoryId(), r.slug(), r.title(), r.durationDays(),
                r.durationNights(), r.departFrom(), r.transport(), r.cancelPolicy(), r.description(), r.actorUserId(), r.code(), r.summary(), r.meetingPoint(), r.saleMode(), r.privateMinPax(), r.privateRefPrice())));
    }

    @Operation(summary = "Gá»­i tour duyá»‡t")
    @PostMapping("/{tourId}/publish")
    public TourSummaryResponse submit(@PathVariable Long tourId, @RequestParam Long actorUserId) {
        return toResponse(manageTours.publish(tourId, actorUserId));
    }

    @PostMapping("/{tourId}/hide")
    public TourSummaryResponse hide(@PathVariable Long tourId, @RequestParam Long actorUserId) {
        return toResponse(manageTours.hide(tourId, actorUserId));
    }

    @PostMapping("/{tourId}/show")
    public TourSummaryResponse show(@PathVariable Long tourId, @RequestParam Long actorUserId) {
        return toResponse(manageTours.show(tourId, actorUserId));
    }

    @Operation(summary = "Xem lá»‹ch khá»Ÿi hÃ nh")
    @GetMapping("/{tourId}/departures")
    public java.util.List<TourDepartureResponse> departures(@PathVariable Long tourId) {
        return manageTours.listDepartures(tourId).stream().map(this::toDepartureResponse).toList();
    }

    @Operation(summary = "ThÃªm lá»‹ch khá»Ÿi hÃ nh")
    @PostMapping("/{tourId}/departures")
    public TourDepartureResponse createDeparture(@PathVariable Long tourId, @Valid @RequestBody SaveDepartureRequest r) {
        return toDepartureResponse(manageTours.saveDeparture(new SaveDepartureCommand(null, tourId, r.departDate(), r.adultPrice(),
                r.childPrice(), r.capacity(), r.description(), r.actorUserId())));
    }

    @Operation(summary = "Cáº­p nháº­t lá»‹ch khá»Ÿi hÃ nh")
    @PutMapping("/{tourId}/departures/{departureId}")
    public TourDepartureResponse updateDeparture(@PathVariable Long tourId, @PathVariable Long departureId, @Valid @RequestBody SaveDepartureRequest r) {
        return toDepartureResponse(manageTours.saveDeparture(new SaveDepartureCommand(departureId, tourId, r.departDate(), r.adultPrice(),
                r.childPrice(), r.capacity(), r.description(), r.actorUserId())));
    }

    @Operation(summary = "Äá»•i tráº¡ng thÃ¡i khá»Ÿi hÃ nh")
    @PatchMapping("/{tourId}/departures/{departureId}/status")
    public TourDepartureResponse changeDepartureStatus(@PathVariable Long tourId, @PathVariable Long departureId,
            @Valid @RequestBody ChangeDepartureStatusRequest r) {
        return toDepartureResponse(manageTours.changeDepartureStatus(new ChangeDepartureStatusCommand(tourId, departureId, r.status().toUpperCase(), r.actorUserId())));
    }

    private TourDepartureResponse toDepartureResponse(TourDepartureResult d) {
        return new TourDepartureResponse(d.id(), d.tourId(), d.departDate(), d.adultPrice(), d.childPrice(), d.capacity(), d.seatsHeld(), d.status());
    }

    @Operation(summary = "Cáº­p nháº­t ná»™i dung tour")
    @PutMapping("/{tourId}/content")
    public ResponseEntity<Void> saveContent(@PathVariable Long tourId, @Valid @RequestBody SaveTourContentRequest r) {
        var destinations = r.destinations().stream().map(d -> new SaveTourContentCommand.DestinationItem(d.destinationId(), d.primary())).toList();
        var images = r.images().stream().map(i -> new SaveTourContentCommand.ImageItem(i.fileId(), i.alt(), i.sortOrder())).toList();
        var days = r.days().stream().map(d -> new SaveTourContentCommand.DayItem(d.dayNo(), d.title(), d.stops().stream()
                .map(s -> new SaveTourContentCommand.StopItem(s.atTime(), s.title(), s.sortOrder())).toList())).toList();
        var inclusions = r.inclusions().stream().map(i -> new SaveTourContentCommand.InclusionItem(i.kind().toUpperCase(), i.content(), i.sortOrder())).toList();
        saveTourContent.execute(new SaveTourContentCommand(tourId, destinations, images, days, inclusions, r.actorUserId()));
        return ResponseEntity.noContent().build();
    }
}

