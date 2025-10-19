//package com.example.mb.security;
//
//import io.jsonwebtoken.*;
//import io.jsonwebtoken.io.Decoders;
//import io.jsonwebtoken.security.Keys;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.security.core.Authentication;
//import org.springframework.stereotype.Component;
//
//import javax.crypto.SecretKey;
//import java.security.Key;
//import java.util.Date;
//
//@Component
//public class JwtUtils {
////
//    @Value("${jwt.secret}")
//    private String jwtSecret;
//
////    String base64Secret = "RAavrO7FuyZQ23/IEIULOyo3thXkNtFoBmUD6+QfKmY2E8eRVSB3C8/ZRUGz/6Rj2GQmiLLOFq5J7AtyANYrxQ==";
////
////    // Check the length of the decoded key (should be >= 64 bytes)
////    Key jwtSecret = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
//
//
//
//    @Value("${jwt.expiration}")
//    private long jwtExpirationMs;
//
//    private SecretKey getSigningKey() {
//        // Decode Base64-encoded secret key from application.properties
//        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
//        return Keys.hmacShaKeyFor(keyBytes);
//    }
//
//    public String generateJwtToken(Authentication authentication) {
//        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
//
//        return Jwts.builder()
//                .setSubject(userPrincipal.getUsername())
//                .setIssuedAt(new Date())
//                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
//                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
//                .compact();
//    }
//
//    public String getUserNameFromJwtToken(String token) {
//        return Jwts.parserBuilder()
//                .setSigningKey(getSigningKey())
//                .build()
//                .parseClaimsJws(token)
//                .getBody()
//                .getSubject();
//    }
//
//    public boolean validateJwtToken(String authToken) {
//        try {
//            Jwts.parserBuilder()
//                    .setSigningKey(getSigningKey())
//                    .build()
//                    .parseClaimsJws(authToken);
//            return true;
//        } catch (JwtException | IllegalArgumentException e) {
//            System.err.println("Invalid JWT token: " + e.getMessage());
//            return false;
//        }
//    }
//}

package com.example.mb.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtils {

    // 1. Define the SECRET KEY STRING. This string MUST decode to at least 512 bits (64 bytes).
    // The provided string is 88 characters and decodes to exactly 64 bytes (512 bits).
    private static final String BASE64_SECRET = "RAavrO7FuyZQ23/IEIULOyo3thXkNtFoBmUD6+QfKmY2E8eRVSB3C8/ZRUGz/6Rj2GQmiLLOFq5J7AtyANYrxQ==";

    // 2. Define the SECURE KEY OBJECT. Initialize it ONCE as a final field.
    // This ensures the key size check passes during object construction.
    private final SecretKey signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(BASE64_SECRET));

    // Optional: If you must use application.properties, inject the secret here instead:
    /*
    private final SecretKey signingKey;

    public JwtUtils(@Value("${jwt.secret}") String secret) {
        // Ensure the secret from properties is also long enough
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }
    */

    @Value("${jwt.expiration}")
    long jwtExpirationMs;

    // The key getter simply returns the pre-calculated, secure key.
    private SecretKey getSigningKey() {
        return this.signingKey;
    }

    public String generateJwtToken(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        return Jwts.builder()
                .setSubject(userPrincipal.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    public String getUserNameFromJwtToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public boolean validateJwtToken(String authToken) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(authToken);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            System.err.println("Invalid JWT token: " + e.getMessage());
            return false;
        }
    }
}
