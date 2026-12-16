package com.unou.presentation.rest.controller.travel.admin;

import com.unou.application.dto.command.CreateEventCommand;
import com.unou.application.port.in.CreateEventUseCase;
import com.unou.application.port.in.ListEventsUseCase;
import com.unou.application.dto.result.TravelResults.EventResult;
import com.unou.presentation.rest.request.travel.CreateEventRequest;
import com.unou.presentation.rest.response.travel.TravelEventResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {
    private final CreateEventUseCase createEvent;
    private final ListEventsUseCase listEvents;
    @Operation(summary = "Xem danh sách sự kiện")
    @GetMapping public List<TravelEventResponse> list(@RequestParam(required = false) Long ownerUserId,
                                                      @RequestParam(required = false) Long companyId) {
        return (companyId != null ? listEvents.byCompany(companyId) : listEvents.byOwner(ownerUserId)).stream().map(this::toResponse).toList();
    }
    @Operation(summary = "Xem chi tiết sự kiện")
    @GetMapping("/{code}") public TravelEventResponse get(@PathVariable String code) { return toResponse(listEvents.byCode(code)); }
    @Operation(summary = "Tạo sự kiện nháp")
    @PostMapping public ResponseEntity<TravelEventResponse> create(@Valid @RequestBody CreateEventRequest r) {
        EventResult event = createEvent.execute(new CreateEventCommand(r.companyId(), r.ownerUserId(), r.name(), r.kind(), r.departureId(),
                r.startAt(), r.endAt(), r.meetingPoint(), r.contactName(), r.contactPhone(), r.description()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{code}").buildAndExpand(event.code()).toUri();
        return ResponseEntity.created(location).body(toResponse(event));
    }
    private TravelEventResponse toResponse(EventResult e) {
        return new TravelEventResponse(e.id(), e.companyId(), e.ownerUserId(), e.code(), e.name(), e.kind(), e.departureId(),
                e.startAt(), e.endAt(), e.meetingPoint(), e.contactName(), e.contactPhone(), e.status());
    }
}

