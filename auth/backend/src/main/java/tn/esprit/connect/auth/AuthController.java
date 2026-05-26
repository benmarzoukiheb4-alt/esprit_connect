package tn.esprit.connect.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.connect.auth.dto.LoginRequest;
import tn.esprit.connect.auth.dto.LoginResponse;
import tn.esprit.connect.auth.dto.RegisterRequest;
import tn.esprit.connect.security.JwtService;
import tn.esprit.connect.user.AccountStatus;
import tn.esprit.connect.user.RoleName;
import tn.esprit.connect.user.UserEntity;
import tn.esprit.connect.user.UserRepository;
import tn.esprit.connect.user.UserService;
import tn.esprit.connect.user.dto.UserResponse;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthController(UserService userService,
                          AuthService authService,
                          UserRepository userRepository,
                          JwtService jwtService) {
        this.userService = userService;
        this.authService = authService;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        RoleName role = userService.resolveRole(request, null);
        UserResponse created = userService.register(request, role);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        long userId = (Long) auth.getPrincipal();
        return userRepository.findById(userId)
                .map(u -> ResponseEntity.ok(UserResponse.from(u)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    public record RefreshRequest(@NotBlank String refreshToken) {}

    public record RefreshResponse(String tokenType, String accessToken, long expiresInMs) {}

    @PostMapping("/refresh")
    public RefreshResponse refresh(@Valid @RequestBody RefreshRequest req) {
        try {
            var claims = jwtService.validateAndExtract(req.refreshToken());
            Number userId = (Number) claims.get("userId");
            UserEntity user = userRepository.findById(userId.longValue())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable."));
            String newToken = jwtService.generateToken(user);
            return new RefreshResponse("Bearer", newToken, jwtService.getExpirationMs());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token invalide ou expiré.");
        }
    }

    public record VerifyEmailRequest(@NotBlank String token) {}

    @PostMapping("/verify-email")
    @Transactional
    public Map<String, String> verifyEmail(@Valid @RequestBody VerifyEmailRequest req) {
        try {
            var claims = jwtService.validateAndExtract(req.token());
            String purpose = claims.get("purpose", String.class);
            if (!"email-verify".equals(purpose)) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Token invalide.");
            }
            Number userId = (Number) claims.get("userId");
            UserEntity user = userRepository.findById(userId.longValue())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable."));
            user.setEmailVerified(true);
            if (user.getStatus() == AccountStatus.PENDING) {
                user.setStatus(AccountStatus.PENDING_ADMIN_REVIEW);
            }
            userRepository.save(user);
            return Map.of(
                    "message", "Email vérifié avec succès.",
                    "timestamp", Instant.now().toString()
            );
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Lien de vérification invalide ou expiré.");
        }
    }
}
