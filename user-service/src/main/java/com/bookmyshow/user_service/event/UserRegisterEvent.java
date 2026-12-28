package com.bookmyshow.user_service.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisterEvent {

    private Long userId;
    private String name;
    private String email;

}
