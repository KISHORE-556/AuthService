package dev.kishore.authservice.Service;

import dev.kishore.authservice.Exceptions.UserAlreadyRegisteredException;

import dev.kishore.authservice.Model.RefreshToken;
import dev.kishore.authservice.Model.User;
import dev.kishore.authservice.Repository.RefreshTokenRepository;
import dev.kishore.authservice.Repository.UserRepository;
import dev.kishore.authservice.Security.jwt.JwtUtil;
import dev.kishore.authservice.dtos.userDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class AuthService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    private final JwtUtil jwtUtil;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${oauth.google.client-id:}")
    private String googleClientId;

    public AuthService(UserRepository userRepository,
                        RefreshTokenRepository refreshTokenRepository,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtUtil = jwtUtil;
    }

    // ============================== LOGIN ==============================
    public ResponseEntity<Map<String, Object>> login(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not registered. Please sign up.")
                );

        if (!passwordEncoder.matches(password, user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return buildLoginResponse(user);
    }

    public ResponseEntity<Map<String, Object>> oauthGoogleLogin(String idToken) {
        String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken;
        Map<String, String> tokenInfo;

        try {
            tokenInfo = restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid Google ID token"));
        }

        if (tokenInfo == null || !"true".equalsIgnoreCase(tokenInfo.get("email_verified"))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Google account email is not verified"));
        }

        String email = tokenInfo.get("email");
        String name = tokenInfo.getOrDefault("name", "Google User");
        String audience = tokenInfo.get("aud");

        if (email == null || email.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Google token does not contain email"));
        }

        // Enforce the expected Google OAuth client ID when configured.
        if (googleClientId != null && !googleClientId.isBlank() && !googleClientId.equals(audience)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Google token audience mismatch"));
        }

        User user = userRepository.findByEmail(email)
                .orElseGet(() -> createOAuthUser(email, name));

        return buildLoginResponse(user);
    }

    private User createOAuthUser(String email, String name) {
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        return userRepository.save(user);
    }

    private ResponseEntity<Map<String, Object>> buildLoginResponse(User user) {

        String jwtToken = jwtUtil.generateToken(user);
        RefreshToken refreshToken = createRefreshToken(user);
        Map<String, Object> response = new HashMap<>();
        response.put("token", jwtToken);
        response.put("refreshToken", refreshToken.getToken());
        response.put("user", convertToDto(user));

        return ResponseEntity.ok(response);
    }

    // ============================== SIGNUP ==============================
    public userDto signUp(String email, String name, String password) {

        if (userRepository.findByEmail(email).isPresent()) {
            throw new UserAlreadyRegisteredException(
                    "User already registered. Please login."
            );
        }



        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setPassword(passwordEncoder.encode(password));


        User savedUser = userRepository.save(user);
        return convertToDto(savedUser);
    }

    private RefreshToken createRefreshToken(User user) {

        // Invalidate old refresh token if exists
        refreshTokenRepository.deleteByUser(user);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(Instant.now().plus(30, ChronoUnit.DAYS));

        return refreshTokenRepository.save(refreshToken);
    }

    public ResponseEntity<?> refreshAccessToken(String token) {

        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Refresh token expired");
        }

        User user = refreshToken.getUser();
        String newAccessToken = jwtUtil.generateToken(user);

        return ResponseEntity.ok(
                Map.of("accessToken", newAccessToken)
        );
    }

    public void logout(String refreshToken) {

        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() ->
                        new RuntimeException("Invalid refresh token"));

        refreshTokenRepository.delete(token);
    }




    // ============================== DTO ==============================
    private userDto convertToDto(User user) {
        userDto dto = new userDto();
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());

        return dto;
    }
}
