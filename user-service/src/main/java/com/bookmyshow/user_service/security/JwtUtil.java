package com.bookmyshow.user_service.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Configuration
public class JwtUtil {

    private final SecretKey key;
    private final Long expireationMs;

    public JwtUtil(@Value("${jwt.secret}") String secretKey,
                   @Value("${jwt.expiration-ms}") Long expirationMs){

        this.key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        this.expireationMs = expirationMs;


    }

    public String generateAccessToken(String email,Long userId){
        Date now = new Date();

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("email",email)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expireationMs))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

    }

}
