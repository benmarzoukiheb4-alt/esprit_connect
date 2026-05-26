package tn.esprit.connect.linkedin.oauth;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory store for OAuth2 state parameters (CSRF protection).
 * States expire after 10 minutes.
 */
@Component
public class LinkedInStateStore {

    private static final int TTL_SECONDS = 600;

    private final Map<String, Instant> store = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public String generateState() {
        byte[] bytes = new byte[24];
        random.nextBytes(bytes);
        String state = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        purgeExpired();
        store.put(state, Instant.now().plusSeconds(TTL_SECONDS));
        return state;
    }

    public boolean consumeState(String state) {
        if (state == null) return false;
        Instant expiry = store.remove(state);
        return expiry != null && Instant.now().isBefore(expiry);
    }

    private void purgeExpired() {
        Instant now = Instant.now();
        store.entrySet().removeIf(e -> now.isAfter(e.getValue()));
    }
}
