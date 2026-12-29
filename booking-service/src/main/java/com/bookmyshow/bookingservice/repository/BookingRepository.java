package com.bookmyshow.bookingservice.repository;

import com.bookmyshow.bookingservice.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking,Long> {
    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);
}
