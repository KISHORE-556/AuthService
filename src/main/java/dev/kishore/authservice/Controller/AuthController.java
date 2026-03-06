package dev.kishore.authservice.Controller;

import dev.kishore.authservice.Service.AuthService;
import dev.kishore.authservice.dtos.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // ===================== SIGNUP =====================
    @PostMapping("/signup")
    public userDto signUp(@RequestBody signupRequestDto request) {
        return authService.signUp(
                request.getEmail(),
                request.getName(),
                request.getPassword()
        );
    }

    // ===================== LOGIN ======================
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody LoginRequestDto request) {

        return authService.login(
                request.getEmail(),
                request.getPassword()
        );
    }

    // ===================== OAUTH LOGIN =================
    @PostMapping("/oauth/google")
    public ResponseEntity<Map<String, Object>> oauthGoogleLogin(
            @RequestBody OAuthLoginRequestDto request) {
        return authService.oauthGoogleLogin(request.getIdToken());
    }

    // ===================== TEST (PROTECTED) ===========
    @PostMapping("/test")
    public String test() {
        return "hello!";
    }

    // ===================== LOGOUT (JWT STATeless) =====
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody LogoutRequestDto request) {
        authService.logout(request.getRefreshToken());
        return ResponseEntity.ok("Logged out successfully");
    }


    //=====================Refresh Token====================
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshTokenRequestDto request) {
        return authService.refreshAccessToken(request.getRefreshToken());
    }
}
