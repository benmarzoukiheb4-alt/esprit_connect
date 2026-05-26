package tn.esprit.connect.linkedin.oauth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.connect.auth.AuthService;
import tn.esprit.connect.auth.dto.LoginResponse;
import tn.esprit.connect.linkedin.oauth.dto.LinkedInTokenResponse;
import tn.esprit.connect.linkedin.oauth.dto.LinkedInUserInfo;
import tn.esprit.connect.user.UserEntity;
import tn.esprit.connect.user.UserService;

import java.net.URI;

@RestController
@RequestMapping("/auth/linkedin")
public class LinkedInOAuthController {

    private static final Logger log = LoggerFactory.getLogger(LinkedInOAuthController.class);

    private final LinkedInOAuthService oauthService;
    private final LinkedInStateStore stateStore;
    private final UserService userService;
    private final AuthService authService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public LinkedInOAuthController(LinkedInOAuthService oauthService,
                                   LinkedInStateStore stateStore,
                                   UserService userService,
                                   AuthService authService) {
        this.oauthService = oauthService;
        this.stateStore = stateStore;
        this.userService = userService;
        this.authService = authService;
    }

    /** Step 1 — redirect browser to LinkedIn authorization page */
    @GetMapping
    public ResponseEntity<Void> initiateLogin() {
        String state = stateStore.generateState();
        String authUrl = oauthService.buildAuthorizationUrl(state);
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, authUrl)
                .build();
    }

    /** Step 2 — LinkedIn redirects here after user grants permission */
    @GetMapping("/callback")
    public ResponseEntity<Void> callback(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String error) {

        if (error != null || code == null) {
            log.warn("LinkedIn OAuth error: {}", error);
            return redirect(frontendUrl + "/login?error=linkedin_denied");
        }

        if (!stateStore.consumeState(state)) {
            log.warn("Invalid or expired OAuth state: {}", state);
            return redirect(frontendUrl + "/login?error=linkedin_invalid_state");
        }

        try {
            LinkedInTokenResponse tokenResponse = oauthService.exchangeCodeForToken(code);
            LinkedInUserInfo userInfo = oauthService.fetchUserInfo(tokenResponse.accessToken());

            UserEntity user = userService.findOrCreateFromLinkedIn(userInfo);
            LoginResponse loginResponse = authService.loginFromLinkedIn(user);

            String successUrl = frontendUrl + "/auth/success"
                    + "?token=" + loginResponse.accessToken()
                    + "&expiresIn=" + loginResponse.expiresInMs();
            return redirect(successUrl);

        } catch (Exception ex) {
            log.error("LinkedIn callback error", ex);
            return redirect(frontendUrl + "/login?error=linkedin_error");
        }
    }

    private ResponseEntity<Void> redirect(String url) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, url)
                .build();
    }
}
