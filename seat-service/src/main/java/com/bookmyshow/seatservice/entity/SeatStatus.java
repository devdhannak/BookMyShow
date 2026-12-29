package com.bookmyshow.seatservice.entity;

public enum SeatStatus {

    AVAILABLE,
    HELD, // only for internal purpose [ store in redis ]
    BOOKED

}
