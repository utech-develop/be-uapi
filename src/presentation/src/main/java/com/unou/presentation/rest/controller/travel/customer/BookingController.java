package com.unou.presentation.rest.controller.travel.customer;

import com.unou.application.dto.command.ChangeBookingStatusCommand;
import com.unou.application.dto.command.CreateBookingCommand;
import com.unou.application.port.in.ChangeBookingStatusUseCase;
import com.unou.application.port.in.CreateBookingUseCase;
import com.unou.application.port.in.LookupBookingUseCase;
import com.unou.application.port.in.ListMyTripsUseCase;
import com.unou.application.dto.result.TravelResults.BookingResult;
import com.unou.presentation.rest.request.travel.ChangeBookingStatusRequest;
import com.unou.presentation.rest.request.travel.CreateBookingRequest;
import com.unou.presentation.rest.response.travel.BookingResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
@Validated
public class BookingController {
    private final CreateBookingUseCase createBooking;
    private final LookupBookingUseCase lookupBooking;
    private final ChangeBookingStatusUseCase changeBookingStatus;
    private final ListMyTripsUseCase listMyTrips;

    @Operation(summary = "Tạo yêu cầu đặt tour")
    @PostMapping
    public ResponseEntity<BookingResponse> create(@Valid @RequestBody CreateBookingRequest request) {
        BookingResult booking = createBooking.execute(new CreateBookingCommand(request.departureId(), request.userId(), request.contactName(),
                request.contactPhone(), request.contactEmail(), request.adults(), request.children(), request.description()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{code}").buildAndExpand(booking.code()).toUri();
        return ResponseEntity.created(location).body(toResponse(booking));
    }

    @Operation(summary = "Tra cứu mã đặt chỗ")
    @GetMapping("/lookup")
    public BookingResponse lookup(@RequestParam @NotBlank String code, @RequestParam @NotBlank String phone) {
        return toResponse(lookupBooking.execute(code, phone));
    }

    @Operation(summary = "Xem thông tin đặt chỗ")
    @GetMapping("/{code}")
    public BookingResponse getByCode(@PathVariable String code, @RequestParam @NotBlank String phone) {
        return toResponse(lookupBooking.execute(code, phone));
    }

    @Operation(summary = "Xem chuyến đi của tôi")
    @GetMapping("/my-trips")
    public List<BookingResponse> myTrips(@RequestParam Long userId) {
        return listMyTrips.execute(userId).stream().map(this::toResponse).toList();
    }

    @Operation(summary = "Cập nhật trạng thái đặt chỗ")
    @PatchMapping("/{code}/status")
    public BookingResponse changeStatus(@PathVariable String code, @Valid @RequestBody ChangeBookingStatusRequest request) {
        return toResponse(changeBookingStatus.execute(new ChangeBookingStatusCommand(code,
                request.status(), request.actorUserId(), request.reason())));
    }

    private BookingResponse toResponse(BookingResult b) {
        return new BookingResponse(b.id(), b.code(), b.departureId(), b.tourId(), b.companyId(), b.userId(), b.contactName(),
                b.contactPhone(), b.contactEmail(), b.adults(), b.children(), b.adultPrice(), b.childPrice(), b.totalAmount(),
                b.status(), b.holdExpiresAt(), b.createdAt(), b.confirmedAt(), b.paidAt());
    }
}

