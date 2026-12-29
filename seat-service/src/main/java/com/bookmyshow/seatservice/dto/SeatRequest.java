package com.bookmyshow.seatservice.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeatRequest {

    @NotNull(message = "Show id is required")
    private Long showId;

    @NotEmpty(message = "Select at least one seat")
    @Size(max = 10,message = "You can select at most 10 seat at a time.")
    List<String> seatNumber;

    @NotNull(message = "user id is required.")
    private Long userId;

}
