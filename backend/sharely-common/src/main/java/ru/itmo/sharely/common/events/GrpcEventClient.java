package ru.itmo.sharely.common.events;

import io.grpc.ManagedChannel;
import io.grpc.Metadata;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;
import io.grpc.stub.MetadataUtils;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.events.grpc.EventDeliveryServiceGrpc;
import ru.itmo.sharely.common.events.grpc.EventRequest;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class GrpcEventClient {

    private static final Metadata.Key<String> AUTHORIZATION =
            Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER);

    private final Map<String, ManagedChannel> channels = new ConcurrentHashMap<>();

    public void deliver(String target, long id, String type, String payloadJson, String idempotencyKey, String token) {
        ManagedChannel channel = channels.computeIfAbsent(target, this::open);
        Metadata metadata = new Metadata();
        metadata.put(AUTHORIZATION, "Bearer " + token);
        EventDeliveryServiceGrpc.EventDeliveryServiceBlockingStub stub = EventDeliveryServiceGrpc
                .newBlockingStub(channel)
                .withInterceptors(MetadataUtils.newAttachHeadersInterceptor(metadata))
                .withDeadlineAfter(3, TimeUnit.SECONDS);
        EventRequest request = EventRequest.newBuilder()
                .setId(id)
                .setType(type)
                .setPayloadJson(payloadJson == null ? "{}" : payloadJson)
                .setIdempotencyKey(idempotencyKey == null ? "" : idempotencyKey)
                .build();
        stub.deliver(request);
    }

    private ManagedChannel open(String target) {
        return NettyChannelBuilder.forTarget(target)
                .usePlaintext()
                .keepAliveTime(30, TimeUnit.SECONDS)
                .keepAliveTimeout(10, TimeUnit.SECONDS)
                .keepAliveWithoutCalls(true)
                .build();
    }

    @PreDestroy
    public void close() {
        for (ManagedChannel channel : channels.values()) {
            channel.shutdown();
            try {
                if (!channel.awaitTermination(3, TimeUnit.SECONDS)) {
                    channel.shutdownNow();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                channel.shutdownNow();
            }
        }
    }
}
