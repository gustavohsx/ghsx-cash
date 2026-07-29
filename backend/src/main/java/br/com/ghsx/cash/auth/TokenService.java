package br.com.ghsx.cash.auth;

import br.com.ghsx.cash.shared.security.CurrentUser;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
  private static final String HMAC_ALGORITHM = "HmacSHA256";

  private final String secret;
  private final Clock clock;

  @Autowired
  public TokenService(@Value("${app.security.token-secret:dev-token-secret-change-me}") String secret) {
    this(secret, Clock.systemUTC());
  }

  TokenService(String secret, Clock clock) {
    this.secret = secret;
    this.clock = clock;
  }

  public String createToken(User user) {
    Instant expiresAt = clock.instant().plus(8, ChronoUnit.HOURS);
    String payload = user.getId() + "|" + user.getEmail() + "|" + expiresAt.getEpochSecond();
    String encodedPayload = base64Url(payload.getBytes(StandardCharsets.UTF_8));
    String signature = sign(encodedPayload);
    return encodedPayload + "." + signature;
  }

  public Optional<CurrentUser> parse(String token) {
    String[] parts = token.split("\\.");
    if (parts.length != 2 || !sign(parts[0]).equals(parts[1])) {
      return Optional.empty();
    }

    String payload = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
    String[] values = payload.split("\\|");
    if (values.length != 3) {
      return Optional.empty();
    }

    Instant expiresAt = Instant.ofEpochSecond(Long.parseLong(values[2]));
    if (expiresAt.isBefore(clock.instant())) {
      return Optional.empty();
    }

    return Optional.of(new CurrentUser(UUID.fromString(values[0]), values[1]));
  }

  private String sign(String value) {
    try {
      Mac mac = Mac.getInstance(HMAC_ALGORITHM);
      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
      return base64Url(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to sign token", exception);
    }
  }

  private String base64Url(byte[] bytes) {
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }
}
