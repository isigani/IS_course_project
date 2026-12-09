package ru.itmo.sharely.core.controller.booking;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.core.dto.booking.BookingDto;
import ru.itmo.sharely.core.dto.booking.DisputeDto;
import ru.itmo.sharely.core.service.booking.BookingService;
import ru.itmo.sharely.core.service.booking.BuyoutFlowService;
import ru.itmo.sharely.core.service.booking.CourierReturnService;
import ru.itmo.sharely.core.service.booking.DisputeService;
import ru.itmo.sharely.core.service.booking.ExtensionService;

@Tag(name = "03. Бронирование и аренда", description = "Расчёт стоимости, бронирование, отмена, продление, выкуп и возврат курьером")
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookings;
    private final ExtensionService extensions;
    private final BuyoutFlowService buyouts;
    private final CourierReturnService courierReturns;
    private final DisputeService disputes;

    @PostMapping("/quote")
    public BookingDto.Quote quote(@Valid @RequestBody BookingDto.Request request) {
        return bookings.quote(request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingDto.Created create(@Valid @RequestBody BookingDto.Request request) {
        return bookings.create(request);
    }

    @GetMapping
    public Page<BookingDto.Booking> mine(Pageable pageable) {
        return bookings.mine(pageable);
    }

    @GetMapping("/{id}")
    public BookingDto.Booking get(@PathVariable long id) {
        return bookings.get(id);
    }

    @PostMapping("/{id}/cancel")
    public BookingDto.Cancelled cancel(@PathVariable long id) {
        return bookings.cancel(id);
    }

    @PostMapping("/{id}/extension/quote")
    public BookingDto.Extension extensionQuote(@PathVariable long id,
                                               @Valid @RequestBody BookingDto.ExtensionRequest request) {
        return extensions.quote(id, request.newEndDate());
    }

    @PostMapping("/{id}/extension")
    public BookingDto.Extension extend(@PathVariable long id,
                                       @Valid @RequestBody BookingDto.ExtensionRequest request) {
        return extensions.request(id, request.newEndDate());
    }

    @GetMapping("/{id}/buyout")
    public BookingDto.BuyoutQuote buyoutQuote(@PathVariable long id) {
        return buyouts.quote(id);
    }

    @PostMapping("/{id}/buyout")
    public BookingDto.Buyout buyout(@PathVariable long id) {
        return buyouts.request(id);
    }

    @PostMapping("/{id}/buyout/cancel")
    public BookingDto.Buyout cancelBuyout(@PathVariable long id) {
        return buyouts.cancel(id);
    }

    @PostMapping("/{id}/courier-return")
    public BookingDto.CourierReturn courierReturn(@PathVariable long id,
                                                  @Valid @RequestBody BookingDto.CourierReturnRequest request) {
        return courierReturns.request(id, request.address());
    }

    @GetMapping("/{id}/dispute")
    public DisputeDto.Response dispute(@PathVariable long id) {
        return disputes.mine(id);
    }

    @PostMapping("/{id}/dispute")
    @ResponseStatus(HttpStatus.CREATED)
    public DisputeDto.Response openDispute(@PathVariable long id, @Valid @RequestBody DisputeDto.OpenRequest request) {
        return disputes.open(id, request);
    }
}
