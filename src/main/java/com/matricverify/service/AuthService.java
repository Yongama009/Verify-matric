package com.matricverify.service;

import com.matricverify.dto.AuthResponse;
import com.matricverify.dto.LoginRequest;
import com.matricverify.dto.RegisterRequest;
import com.matricverify.entity.User;
import com.matricverify.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final CryptoService cryptoService;
    private final SecretKey jwtKey;
    private final SecureRandom random = new SecureRandom();
    private final Map<String, String> otps = new ConcurrentHashMap<>();

    public AuthService(UserRepository userRepository,
                       CryptoService cryptoService,
                       @Value("${app.jwt-secret}") String jwtSecret) {
        this.userRepository = userRepository;
        this.cryptoService = cryptoService;
        if (jwtSecret == null || jwtSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("JWT secret must contain at least 32 bytes");
        }
        this.jwtKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public void sendOtp(String idNumber) {
        String normalizedId = normalizeId(idNumber);
        if (!normalizedId.matches("\\d{13}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A valid 13-digit South African ID number is required");
        }

        String otp = String.format("%06d", random.nextInt(1_000_000));
        otps.put(normalizedId, otp);

        // Replace this log/SMS hook with a production OTP provider.
        System.out.println("Development OTP for " + normalizedId + ": " + otp);
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedId = normalizeId(request.getIdNumber());
        String expectedOtp = otps.get(normalizedId);
        if (expectedOtp == null || request.getOtp() == null
                || !expectedOtp.equals(request.getOtp().trim())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Invalid or expired OTP");
        }

        String idHash = cryptoService.sha256(normalizedId);
        User user = userRepository.findByIdNumberHash(idHash)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Invalid credentials"));
        otps.remove(normalizedId);

        long now = System.currentTimeMillis();
        String token = Jwts.builder()
                .subject(user.getId().toString())
                .issuedAt(new Date(now))
                .expiration(new Date(now + 30 * 60 * 1000))
                .signWith(jwtKey)
                .compact();
        return new AuthResponse(user.getId(), token, "Login successful");
    }

    public AuthResponse register(RegisterRequest request) {
        String normalizedId = normalizeId(request.getIdNumber());
        if (!normalizedId.matches("\\d{13}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A valid 13-digit South African ID number is required");
        }

        String idHash = cryptoService.sha256(normalizedId);
        if (userRepository.findByIdNumberHash(idHash).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A user with this ID number already exists");
        }

        User user = new User();
        user.setIdNumberEncrypted(cryptoService.encrypt(normalizedId));
        user.setIdNumberHash(idHash);
        user.setFirstName(request.getFirstName().trim());
        user.setSurname(request.getSurname().trim());
        user.setMaidenSurname(request.getMaidenSurname());
        user.setDateOfBirth(LocalDateTime.of(
                request.getDateOfBirth(), java.time.LocalTime.MIDNIGHT));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setEmail(request.getEmail());
        user = userRepository.save(user);

        long now = System.currentTimeMillis();
        String token = Jwts.builder()
                .subject(user.getId().toString())
                .issuedAt(new Date(now))
                .expiration(new Date(now + 30 * 60 * 1000))
                .signWith(jwtKey)
                .compact();
        return new AuthResponse(user.getId(), token, "Registration successful");
    }

    public String getUserIdFromToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(jwtKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }
    }

    private String normalizeId(String idNumber) {
        return idNumber == null ? "" : idNumber.replaceAll("\\s", "");
    }
}