package com.bookmyshow.bookingservice.controller;

import com.bookmyshow.bookingservice.dto.BookingResponse;
import com.bookmyshow.bookingservice.dto.ConfirmBookingRequest;
import com.bookmyshow.bookingservice.dto.CreateBookingRequest;
import com.bookmyshow.bookingservice.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponse> create(
            @Valid @RequestBody CreateBookingRequest request,
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader(value = "X-User-Email",required = false) String email
            ){

        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(userId,email,request));
    }

    @PostMapping("/{id}/confirm")
    public BookingResponse confirm(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody ConfirmBookingRequest request
            ){
        return bookingService.confirmBooking(userId,id,request);
    }

    @PostMapping("/{id}/cancle")
    public BookingResponse cancle(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id
    ){
        return bookingService.cancleBooking(userId,id);
    }

    @GetMapping("/mybookings")
    public List<BookingResponse> myBookings(
            @RequestHeader("X-User-Id") Long userId
            ){
        return bookingService.myBookings(userId);
    }

    @GetMapping("/{id}")
    public BookingResponse get(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id
            ){
        return  bookingService.getBooking(userId,id);
    }


}
