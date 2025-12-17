package com.ram.jwt_auto.config;
import com.ram.jwt_auto.security.CustomUserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.PublicKey;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secretKey;       // Base64 encoded secret

    @Value("${jwt.expiration}")
    private long expiration;        // In milliseconds

    // HELPER: Decode Base64 to SecretKey

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(java.util.Base64.getDecoder().decode(secretKey));
    }

    // 1. Generate Token

    public String generateToken(CustomUserDetails userDetails) {

        String role = userDetails.getAuthorities()
                .iterator()
                .next()
                .getAuthority(); // ROLE_ADMIN / ROLE_DOCTOR / ROLE_RECEPTIONIST

        return Jwts.builder()
                .setSubject(userDetails.getUsername())      // username
                .claim("role", role)                        // add role
                .setIssuedAt(new Date())                    // issued time
                .setExpiration(new Date(System.currentTimeMillis() + expiration))  // expiry time
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)               // sign token
                .compact();
    }

    // 2. Extract Username
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }


    // 3. Extract Role
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    // 4. Validate Token
    public boolean validateToken(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    // 5. Check Expiry
    // --------------------------------------------
    private boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    // 6. Decode Claims
    // --------------------------------------------
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }



}

