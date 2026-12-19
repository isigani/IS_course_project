package ru.itmo.sharely.common.events;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.grpc.Context;
import io.grpc.Contexts;
import io.grpc.Metadata;
import io.grpc.Server;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.Status;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import io.grpc.stub.StreamObserver;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.events.grpc.EventDeliveryServiceGrpc;
import ru.itmo.sharely.common.events.grpc.EventRequest;
import ru.itmo.sharely.common.events.grpc.EventResponse;
import ru.itmo.sharely.common.security.JwtConfig;
import ru.itmo.sharely.common.security.Roles;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@ConditionalOnProperty(name = "sharely.events.receiver-enabled", havingValue = "true")
public class GrpcEventServer {

    private static final Metadata.Key<String> AUTHORIZATION =
            Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER);
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};

    private final EventProcessor processor;
    private final JwtDecoder jwtDecoder;
    private final ObjectMapper objectMapper;
    private final int port;
    private Server server;

    public GrpcEventServer(EventProcessor processor, JwtDecoder jwtDecoder, ObjectMapper objectMapper,
                           @Value("${sharely.events.grpc-port:0}") int port) {
        this.processor = processor;
        this.jwtDecoder = jwtDecoder;
        this.objectMapper = objectMapper;
        this.port = port;
    }

    @PostConstruct
    public void start() throws IOException {
        if (port <= 0) {
            return;
        }
        server = NettyServerBuilder.forPort(port)
                .intercept(new ServiceAuthInterceptor())
                .addService(new EventDeliveryImpl())
                .build()
                .start();
        log.atInfo().addKeyValue("grpcPort", port).log("gRPC-сервер событий запущен");
    }

    @PreDestroy
    public void stop() {
        if (server == null) {
            return;
        }
        server.shutdown();
        try {
            if (!server.awaitTermination(5, TimeUnit.SECONDS)) {
                server.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            server.shutdownNow();
        }
    }

    private final class ServiceAuthInterceptor implements ServerInterceptor {

        @Override
        public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
                ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {
            String header = headers.get(AUTHORIZATION);
            if (header == null || !header.startsWith("Bearer ")) {
                call.close(Status.UNAUTHENTICATED.withDescription("Отсутствует токен"), new Metadata());
                return new ServerCall.Listener<>() {};
            }
            try {
                Jwt jwt = jwtDecoder.decode(header.substring(7));
                String role = jwt.getClaimAsString(JwtConfig.ROLE_CLAIM);
                if (!Roles.SERVICE.equals(role)) {
                    call.close(Status.PERMISSION_DENIED.withDescription("Требуется роль SERVICE"), new Metadata());
                    return new ServerCall.Listener<>() {};
                }
            } catch (JwtException e) {
                call.close(Status.UNAUTHENTICATED.withDescription("Некорректный токен"), new Metadata());
                return new ServerCall.Listener<>() {};
            }
            return Contexts.interceptCall(Context.current(), call, headers, next);
        }
    }

    private final class EventDeliveryImpl extends EventDeliveryServiceGrpc.EventDeliveryServiceImplBase {

        @Override
        public void deliver(EventRequest request, StreamObserver<EventResponse> responseObserver) {
            try {
                Map<String, Object> payload = request.getPayloadJson().isBlank()
                        ? Map.of()
                        : objectMapper.readValue(request.getPayloadJson(), MAP_TYPE);
                IncomingEvent event = new IncomingEvent(request.getId(), request.getType(), payload);
                processor.process(event, request.getIdempotencyKey());
                responseObserver.onNext(EventResponse.newBuilder().setAccepted(true).build());
                responseObserver.onCompleted();
            } catch (ApiException e) {
                Status status = mapStatus(e.getStatus()).withDescription(e.getMessage());
                responseObserver.onError(status.asRuntimeException());
            } catch (Exception e) {
                log.atError().setCause(e)
                        .addKeyValue("eventId", request.getId())
                        .addKeyValue("eventType", request.getType())
                        .log("Ошибка обработки gRPC-события");
                responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
            }
        }

        private Status mapStatus(HttpStatus httpStatus) {
            if (httpStatus == HttpStatus.CONFLICT) {
                return Status.ALREADY_EXISTS;
            }
            if (httpStatus == HttpStatus.BAD_REQUEST || httpStatus == HttpStatus.UNPROCESSABLE_ENTITY) {
                return Status.INVALID_ARGUMENT;
            }
            return Status.INTERNAL;
        }
    }
}
