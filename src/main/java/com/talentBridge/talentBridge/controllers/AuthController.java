package com.talentBridge.talentBridge.controllers;

import com.talentBridge.talentBridge.dto.AuthResponse;
import com.talentBridge.talentBridge.dto.LoginRequest;
import com.talentBridge.talentBridge.dto.RefreshRequest;
import com.talentBridge.talentBridge.dto.RegisterRequest;
import com.talentBridge.talentBridge.entity.RefreshToken;
import com.talentBridge.talentBridge.entity.User;
import com.talentBridge.talentBridge.model.Role;
import com.talentBridge.talentBridge.repository.UserRepository;
import com.talentBridge.talentBridge.services.RefreshTokenService;
import com.talentBridge.talentBridge.utils.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    // register
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {

        try {
            // check user
            if (userRepository.findByEmail(request.email()).isPresent())
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body("Email already exists");

            // create user
            User user = User.builder()
                    .name(request.name())
                    .phone(request.phone())
                    .email(request.email())
                    .password(passwordEncoder.encode(request.password()))
                    .role(Role.USER)
                    .build();

            // save user
            userRepository.save(user);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body("User registered successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Something went wrong");
        }
    }

    // login
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            User dbUser = userRepository.findByEmail(request.email())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            if (!passwordEncoder.matches(request.password(), dbUser.getPassword())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid Credentials");
            }

            String accessToken = jwtService.generateToken(dbUser.getEmail());
            RefreshToken refreshToken =
                    refreshTokenService.createRefreshToken(dbUser.getEmail());

            // Refresh token cookie
            ResponseCookie cookie = ResponseCookie.from("refreshToken", refreshToken.getToken())
                    .httpOnly(true)
                    .secure(false) // localhost only
                    .path("/")
                    .maxAge(7 * 24 * 60 * 60)
                    .sameSite("Lax")
                    .build();

            return ResponseEntity.ok()
                    .header("Set-Cookie", cookie.toString())
                    .body(new AuthResponse(accessToken, null));

        } catch (RuntimeException ex) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ex.getMessage());

        } catch (Exception ex) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Login failed");
        }
    }


    // refresh user
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@Valid @RequestBody RefreshRequest request) {
        try {
            RefreshToken token = refreshTokenService
                    .findByToken(request.refreshToken())
                    .map(refreshTokenService::verifyExpiration)
                    .orElseThrow(() ->
                            new RuntimeException("Invalid token"));

            String accessToken =
                    jwtService.generateToken(token.getUser().getEmail());

            return ResponseEntity.ok(
                    new AuthResponse(accessToken, request.refreshToken()));
        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Token refresh failed");
        }
    }

    // current user info
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        try {

            String email = authentication.getName();

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // password hide karna important hai
            user.setPassword(null);

            return ResponseEntity.ok(user);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to fetch user");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @CookieValue(name = "refreshToken", required = false) String refreshToken) {

        try {

            if (refreshToken != null) {
                refreshTokenService.deleteByToken(refreshToken);
            }

            // cookie clear
            ResponseCookie cookie = ResponseCookie.from("refreshToken", "")
                    .httpOnly(true)
                    .secure(false)
                    .path("/")
                    .maxAge(0)
                    .build();

            return ResponseEntity.ok()
                    .header("Set-Cookie", cookie.toString())
                    .body("Logged out successfully");

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Logout failed");
        }
    }

}
