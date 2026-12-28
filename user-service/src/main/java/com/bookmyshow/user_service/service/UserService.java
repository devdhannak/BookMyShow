package com.bookmyshow.user_service.service;

import com.bookmyshow.user_service.dto.AuthResponse;
import com.bookmyshow.user_service.dto.LoginRequest;
import com.bookmyshow.user_service.dto.RegisterRequest;
import com.bookmyshow.user_service.entity.User;
import com.bookmyshow.user_service.event.UserRegisterEvent;
import com.bookmyshow.user_service.exception.ApiException;
import com.bookmyshow.user_service.repository.UserRepository;
import com.bookmyshow.user_service.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final KafkaTemplate<String ,String> kafkaTemplate;
    private final ObjectMapper mapper;
    private final JwtUtil jwtUtil;

    private static final String USER_REGISTERED_TOPIC = "user.registered";

    public AuthResponse register(RegisterRequest request){
        log.info("Registration request for email: {}",request.getEmail());

        if(userRepository.existsByEmail(request.getEmail())){
            throw new ApiException(HttpStatus.CONFLICT,"Email already registered.");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        User saved = userRepository.save(user);

        publishUserRegisterEvent(saved);
        return mapToAuthResponse(saved);

    }

    public AuthResponse login(LoginRequest request){
        log.info("Login attempt for email: {}",request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(()-> new ApiException(
                        HttpStatus.UNAUTHORIZED,"User not found."
                ));

        if(!passwordEncoder.matches(request.getPassword(),user.getPassword())){
           throw new ApiException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
        }
        log.info("Login successful.");
        return mapToAuthResponse(user);

    }

    private void publishUserRegisterEvent(User saved) {
        try {
            UserRegisterEvent event = new UserRegisterEvent();
            event.setUserId(saved.getId());
            event.setName(saved.getName());
            event.setEmail(saved.getEmail());

            // we need to serialize the java object using object mapper then send,
            kafkaTemplate.send(USER_REGISTERED_TOPIC,mapper.writeValueAsString(event));
            log.info("Published user.registered event for {}", saved.getEmail());
        } catch (Exception e) {
            log.error("Failed to publish user.registered event: {}",e.getMessage());
        }

    }
    private AuthResponse mapToAuthResponse(User saved) {

        return AuthResponse.builder()
                .userId(saved.getId())
                .name(saved.getName())
                .email(saved.getEmail())
                .accessToken(jwtUtil.generateAccessToken(saved.getEmail(),saved.getId()))
                .build();
    }
}
