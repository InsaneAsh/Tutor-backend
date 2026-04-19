package com.vava.backend.Controller;

import com.vava.backend.DTO.AuthRequest;
import com.vava.backend.DTO.AuthResponse;
import com.vava.backend.DTO.RefreshRequest;
import com.vava.backend.DTO.RegisterRequest;
import com.vava.backend.Entity.RefreshToken;
import com.vava.backend.Entity.Role;
import com.vava.backend.Entity.User;
import com.vava.backend.Repository.RefreshTokenRepository;
import com.vava.backend.Repository.RoleRepository;
import com.vava.backend.Repository.UserRepository;
import com.vava.backend.Security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtils jwtUtils;
    private final RefreshTokenRepository refreshTokenRepository;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        User user = new User();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setStatus("ACTIVE");
        user.setRoles(Set.of(roleRepository.findByName("ROLE_STUDENT").get()));

        userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered");
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserDetails user = userDetailsService.loadUserByUsername(request.getEmail());

        String accessToken = jwtUtils.generateAccessToken(user);
        String refreshToken = jwtUtils.generateRefreshToken(user);
        RefreshToken tokenEntity = RefreshToken.builder()
                .token(refreshToken)
                .user(userRepository.findByEmail(request.getEmail()).get())
                .expiryDate(Instant.now().plus(Duration.ofDays(7)))
                .build();
        System.out.println("New Refresh Token: " + refreshToken);
        refreshTokenRepository.save(tokenEntity);
        List<String> userRoles = tokenEntity.getUser().getRoles().stream().map(Role::getName).toList();
        return ResponseEntity.ok(new AuthResponse(accessToken, refreshToken, userRoles));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshRequest request) {
        String refreshToken = request.getRefreshToken();

        RefreshToken tokenEntity = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));

        if (tokenEntity.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(tokenEntity);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String username = jwtUtils.extractUsername(refreshToken);
        UserDetails user = userDetailsService.loadUserByUsername(username);

        if(!jwtUtils.isTokenValid(request.getRefreshToken(), user)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String newAccessToken = jwtUtils.generateAccessToken(user);
        List<String> userRoles = tokenEntity.getUser().getRoles().stream().map(Role::getName).toList();
        return ResponseEntity.ok(new AuthResponse(newAccessToken, refreshToken, userRoles));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody RefreshRequest request) {

        RefreshToken token = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        refreshTokenRepository.delete(token);
        return ResponseEntity.ok("Logged out successfully");
    }

    @PostMapping("/logout-all")
    public ResponseEntity<?> logoutAll(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        refreshTokenRepository.deleteAllByUser(user);
        return ResponseEntity.ok("Logged out from all devices");
    }
}
