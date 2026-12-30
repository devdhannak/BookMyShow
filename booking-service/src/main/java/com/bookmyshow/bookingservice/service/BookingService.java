package com.bookmyshow.bookingservice.service;

import com.bookmyshow.bookingservice.client.MovieClient;
import com.bookmyshow.bookingservice.client.PaymentClient;
import com.bookmyshow.bookingservice.client.SeatClient;
import com.bookmyshow.bookingservice.dto.*;
import com.bookmyshow.bookingservice.entity.Booking;
import com.bookmyshow.bookingservice.entity.BookingStatus;
import com.bookmyshow.bookingservice.event.BookingEvent;
import com.bookmyshow.bookingservice.event.BookingEventPublisher;
import com.bookmyshow.bookingservice.exception.ApiException;
import com.bookmyshow.bookingservice.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final MovieClient movieClient;
    private final SeatClient seatClient;
    private final PaymentClient paymentClient;
    private final BookingEventPublisher bookingEventPublisher;

    public BookingResponse createBooking(Long userId, String email, CreateBookingRequest request){

        // Step 1: Get Show Details from Movie Service
        ShowDto show = movieClient.getShow(request.getShowId());

        // Step 2: Hold seats
        SeatRequest seatRequest = new SeatRequest(request.getShowId(),request.getSeatNumbers(),userId);
        seatClient.hold(seatRequest);

        // Step 3: PENDING Booking
        BigDecimal amount = show.getPrice().multiply(BigDecimal.valueOf(request.getSeatNumbers().size()));

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setUserEmail(email);
        booking.setShowId(show.getShowId());
        booking.setMovieTitle(show.getMovieTitle());
        booking.setTheatreName(show.getTheatreName());
        booking.setShowTime(show.getShowTime());
        booking.setSeats(String.join(",",request.getSeatNumbers()));
        booking.setAmount(amount);
        booking.setStatus(BookingStatus.PENDING);

        Booking savedBooking = bookingRepository.save(booking);

        // Step 4: Payment Order
        PaymentDtos.OrderResponse orderResponse;
        try {

            orderResponse = paymentClient.createOrder(new PaymentDtos.CreateOrderRequest(booking.getId(),amount));

        } catch (Exception e) {
            log.warn("Could not create payment order for booking - falling booking and releasing seats.",e);
            fail(booking,"Payment order count not be created");
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Payment service unavailable - please try booking again.");

        }

        booking.setPaymentOrderId(orderResponse.getOrderId());
        bookingRepository.save(booking);

        BookingResponse response = mapToBookingResponse(booking);
        response.setPaymentMode(orderResponse.getMode());
        response.setPaymentGatewayKeyId(orderResponse.getKeyId());
        return response;
    }

    public BookingResponse confirmBooking(Long userId,Long bookingId,ConfirmBookingRequest request){

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"Booking not found."));

        if(!booking.getUserId().equals(userId)){
            throw new ApiException(HttpStatus.FORBIDDEN,"Not your booking");
        }

        if(booking.getStatus() != BookingStatus.PENDING){
            return mapToBookingResponse(booking);
        }

        // Step 5: verify payment
        PaymentDtos.VerifyResponse verifyResponse = paymentClient.verify(
                new PaymentDtos.VerifyRequest(bookingId,request.getPaymentId(),request.getSignature())
        );

        if(!verifyResponse.isValid()){
            log.warn("Payment verification failed for booking {} - seats still held for retry",bookingId);
            throw new ApiException(HttpStatus.BAD_REQUEST,"Payment verification failed - please retry.");
        }

        booking.setPaymentId(request.getPaymentId());

        // Step 6: make the seats permanent

        try {
            seatClient.confirm(new SeatRequest(booking.getShowId(),seatList(booking),userId));
        }catch (Exception e){
            log.warn("Seat confirm failed for booking {} -> refunding",bookingId);
            paymentClient.refund(new PaymentDtos.RefundRequest(bookingId));
            fail(booking,"Seat hold expired - payment refunded");
            return mapToBookingResponse(booking);
        }

        // Step 7: DONE
        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);
        bookingEventPublisher.publish("booking.confirm",mapToEvent(booking));
        return mapToBookingResponse(booking);
    }

    public BookingResponse cancleBooking(Long userId,Long bookingId){
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"Booking not found."));

        if(!booking.getUserId().equals(userId)){
            throw new ApiException(HttpStatus.FORBIDDEN,"Not your booking");
        }

        if(booking.getStatus() == BookingStatus.PENDING){
            fail(booking,"Cancelled by user");
        }

        return mapToBookingResponse(booking);
    }

    public List<BookingResponse> myBookings(Long userId){
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToBookingResponse)
                .toList();
    }

    public BookingResponse getBooking(Long userId, Long bookingId){

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"Booking not found."));

        if(!booking.getUserId().equals(userId)){
            throw new ApiException(HttpStatus.FORBIDDEN,"Not your booking");
        }

        return mapToBookingResponse(booking);
    }

    private void  fail(Booking booking,String reason){
        booking.setStatus(BookingStatus.FAILED);
        booking.setFailureReason(reason);
        bookingRepository.save(booking);

        try {
            seatClient.release(new SeatRequest(booking.getShowId(),seatList(booking),booking.getUserId()));
        }catch (Exception e){
            log.warn("Could not release seats for booking {}",booking.getId(),e);
        }
        bookingEventPublisher.publish("booking.failed",mapToEvent(booking));
        log.info("Booking {} failed - {} ",booking.getId(),reason);
    }

    @Scheduled(fixedRate = 60000)
    public void expirePendingBookings(){}

    private List<String> seatList(Booking booking){
        return Arrays.asList(booking.getSeats().split(","));
    }

    private BookingEvent mapToEvent(Booking booking){
        BookingEvent event = new BookingEvent();
        event.setBookingId(booking.getId());
        event.setUserId(booking.getUserId());
        event.setUserEmail(booking.getUserEmail());
        event.setMovieTitle(booking.getMovieTitle());
        event.setTheatreName(booking.getTheatreName());
        event.setShowTime(booking.getShowTime());
        event.setSeats(booking.getSeats());
        event.setAmount(booking.getAmount());
        event.setStatus(booking.getStatus().name());
        event.setReason(booking.getFailureReason());

        return event;
    }

    private BookingResponse mapToBookingResponse(Booking booking){
        BookingResponse response = new BookingResponse();
        response.setBookingId(booking.getId());
        response.setShowId(booking.getShowId());
        response.setMovieTitle(booking.getMovieTitle());
        response.setTheatreName(booking.getTheatreName());
        response.setShowTime(booking.getShowTime());
        response.setSeats(booking.getSeats());
        response.setAmount(booking.getAmount());
        response.setStatus(booking.getStatus());
        response.setFailureReason(booking.getFailureReason());
        response.setCreatedAt(booking.getCreatedAt() == null ? null : booking.getCreatedAt());
        response.setPaymentOrderId(booking.getPaymentOrderId());

        return response;
    }
























}
