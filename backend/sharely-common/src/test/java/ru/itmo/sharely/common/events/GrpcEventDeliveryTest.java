package ru.itmo.sharely.common.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import ru.itmo.sharely.common.security.JwtConfig;
import ru.itmo.sharely.common.security.Roles;
import ru.itmo.sharely.common.security.SecurityProperties;

import javax.crypto.SecretKey;
import java.net.ServerSocket;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GrpcEventDeliveryTest {

    @Test
    @SuppressWarnings("unchecked")
    void deliversEventOverGrpcWithServiceJwtAndRejectsUnauthorized() throws Exception {
        SecurityProperties props = new SecurityProperties(
                "test-secret-test-secret-test-secret-123",
                "sharely",
                Duration.ofHours(1),
                List.of("http://localhost:5173")
        );
        JwtConfig jwtConfig = new JwtConfig();
        SecretKey key = jwtConfig.jwtKey(props);
        JwtEncoder encoder = jwtConfig.jwtEncoder(key);
        ObjectProvider<OAuth2TokenValidator<Jwt>> empty = mock(ObjectProvider.class);
        when(empty.orderedStream()).thenReturn(Stream.empty());
        JwtDecoder decoder = jwtConfig.jwtDecoder(key, props, empty);

        AtomicReference<IncomingEvent> received = new AtomicReference<>();
        EventProcessor processor = mock(EventProcessor.class);
        doAnswer(inv -> {
            received.set(inv.getArgument(0));
            return null;
        }).when(processor).process(any(IncomingEvent.class), eq("outbox-42"));

        int port;
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }

        GrpcEventServer server = new GrpcEventServer(processor, decoder, new ObjectMapper(), port);
        GrpcEventClient client = new GrpcEventClient();
        server.start();
        try {
            assertThatThrownBy(() -> client.deliver(
                    "localhost:" + port, 42L, "PAYMENT_STATUS", "{\"id\":1}", "outbox-42", "invalid-token"))
                    .isInstanceOf(StatusRuntimeException.class)
                    .extracting(e -> ((StatusRuntimeException) e).getStatus().getCode())
                    .isEqualTo(Status.Code.UNAUTHENTICATED);

            String serviceToken = sign(encoder, props, Roles.SERVICE);
            client.deliver("localhost:" + port, 42L, "PAYMENT_STATUS", "{\"payment_id\":7}", "outbox-42", serviceToken);

            assertThat(received.get()).isNotNull();
            assertThat(received.get().id()).isEqualTo(42L);
            assertThat(received.get().type()).isEqualTo("PAYMENT_STATUS");
            assertThat(received.get().payload()).containsEntry("payment_id", 7);
        } finally {
            client.close();
            server.stop();
        }
    }

    private static String sign(JwtEncoder encoder, SecurityProperties props, String role) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .issuer(props.jwtIssuer())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(60))
                .subject("sharely-core")
                .claim(JwtConfig.ROLE_CLAIM, role)
                .claim(JwtConfig.NAME_CLAIM, "sharely-core")
                .build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(JwtConfig.ALGORITHM).build(), claims))
                .getTokenValue();
    }
}
