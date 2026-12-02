package com.errorcause.controller;

import com.errorcause.dto.AuthDtos.*;
import com.errorcause.model.User;
import com.errorcause.model.UserSettings;
import com.errorcause.repository.JwtTokenRepository;
import com.errorcause.repository.UserRepository;
import com.errorcause.repository.UserSettingsRepository;
import com.errorcause.security.AuthenticatedUser;
import com.errorcause.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final UserSettingsRepository userSettingsRepository;
    private final JwtTokenRepository jwtTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String defaultOllamaUrl;
    private final String defaultOllamaModel;

    public AuthController(
            UserRepository userRepository,
            UserSettingsRepository userSettingsRepository,
            JwtTokenRepository jwtTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${errorcause.ollama.base-url}") String defaultOllamaUrl,
            @Value("${errorcause.ollama.default-model}") String defaultOllamaModel) {
        this.userRepository = userRepository;
        this.userSettingsRepository = userSettingsRepository;
        this.jwtTokenRepository = jwtTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.defaultOllamaUrl = defaultOllamaUrl;
        this.defaultOllamaModel = defaultOllamaModel;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request,
            @RequestHeader(value = "X-Client-Type", required = false) String headerClientType) {

        if (userRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este e-mail já está cadastrado.");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole("ROLE_USER");
        user = userRepository.save(user);

        UserSettings settings = new UserSettings();
        settings.setUserId(user.getId());
        settings.setOllamaBaseUrl(defaultOllamaUrl);
        settings.setOllamaModel(defaultOllamaModel);
        settings.setDefaultStack("Java / Spring Boot / React / PostgreSQL");
        userSettingsRepository.save(settings);

        String clientType = request.clientType() != null ? request.clientType() : headerClientType;
        JwtService.IssuedToken issued = jwtService.issueToken(user, clientType);

        UserInfo userInfo = new UserInfo(user.getId(), user.getName(), user.getEmail(), user.getRole(), issued.jti());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse(issued.token(), issued.jti(), issued.expiresAt(), userInfo));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            @RequestHeader(value = "X-Client-Type", required = false) String headerClientType) {

        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
        }

        String clientType = request.clientType() != null ? request.clientType() : headerClientType;
        JwtService.IssuedToken issued = jwtService.issueToken(user, clientType);

        UserInfo userInfo = new UserInfo(user.getId(), user.getName(), user.getEmail(), user.getRole(), issued.jti());
        return ResponseEntity.ok(new AuthResponse(issued.token(), issued.jti(), issued.expiresAt(), userInfo));
    }

    @GetMapping("/me")
    public ResponseEntity<UserInfo> me(@AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(new UserInfo(
                principal.getId(),
                principal.getName(),
                principal.getEmail(),
                principal.getRole(),
                principal.getCurrentJti()
        ));
    }

    @GetMapping("/sessions")
    public ResponseEntity<List<SessionInfo>> activeSessions(@AuthenticationPrincipal AuthenticatedUser principal) {
        List<SessionInfo> sessions = jwtTokenRepository.findByUserIdAndRevokedFalse(principal.getId()).stream()
                .map(t -> new SessionInfo(
                        t.getJti(),
                        t.getClientType(),
                        t.getIssuedAt(),
                        t.getExpiresAt(),
                        t.getJti().equals(principal.getCurrentJti())
                ))
                .toList();
        return ResponseEntity.ok(sessions);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@AuthenticationPrincipal AuthenticatedUser principal) {
        jwtService.revokeByJti(principal.getCurrentJti());
        return ResponseEntity.ok(Map.of(
                "message", "Sessão encerrada e JTI revogado com sucesso.",
                "revokedJti", principal.getCurrentJti()
        ));
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Map<String, Object>> logoutAll(@AuthenticationPrincipal AuthenticatedUser principal) {
        int count = jwtService.revokeAllForUser(principal.getId());
        return ResponseEntity.ok(Map.of(
                "message", "Todas as sessões ativas (JTIs) foram revogadas.",
                "revokedCount", count
        ));
    }
}
