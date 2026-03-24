package br.com.nexus.deploy.config;

import br.com.nexus.deploy.application.event.dto.ChangePreparedPayload;
import br.com.nexus.deploy.application.event.dto.EventEnvelope;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.header.Headers;
import org.apache.kafka.common.serialization.Deserializer;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Slf4j
public class EventEnvelopeDeserializer implements Deserializer<EventEnvelope<ChangePreparedPayload>> {

    private final ObjectMapper objectMapper;

    public EventEnvelopeDeserializer() {
        this.objectMapper = new ObjectMapper().findAndRegisterModules();
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public EventEnvelope<ChangePreparedPayload> deserialize(String topic, byte[] data) {
        return doDeserialize(topic, data);
    }

    @Override
    public EventEnvelope<ChangePreparedPayload> deserialize(String topic, Headers headers, byte[] data) {
        return doDeserialize(topic, data);  // always route through our impl, ignore type headers
    }

    private EventEnvelope<ChangePreparedPayload> doDeserialize(String topic, byte[] data) {
        if (data == null) {
            log.debug("Received null data from topic {}", topic);
            return null;
        }
        try {
            log.debug("Deserializing from topic {}: {}",
                    topic, new String(data, StandardCharsets.UTF_8).substring(0, Math.min(300, data.length)));

            // 1. Parse raw JSON tree
            ObjectNode root = objectMapper.readValue(data, ObjectNode.class);

            // 2. Convert occurredAt from decimal epoch → Instant
            Instant occurredAt = null;
            JsonNode occurredAtNode = root.get("occurredAt");
            if (occurredAtNode != null && !occurredAtNode.isNull()) {
                try {
                    double ts   = occurredAtNode.asDouble();
                    long seconds = (long) ts;
                    long nanos   = (long) ((ts - seconds) * 1_000_000_000L);
                    occurredAt   = Instant.ofEpochSecond(seconds, nanos);
                } catch (Exception e) {
                    log.warn("Could not parse occurredAt: {}", e.getMessage());
                }
            }

            // 3. Convert nested "data" node explicitly → ChangePreparedPayload
            //    (avoids generic type-erasure that would leave it as LinkedHashMap)
            JsonNode dataNode = root.get("data");
            ChangePreparedPayload payload = (dataNode != null && !dataNode.isNull())
                    ? objectMapper.treeToValue(dataNode, ChangePreparedPayload.class)
                    : null;

            // 4. Build envelope manually — no generic guesswork for Jackson
            return EventEnvelope.<ChangePreparedPayload>builder()
                    .eventId(text(root, "eventId"))
                    .eventType(text(root, "eventType"))
                    .version(text(root, "version"))
                    .occurredAt(occurredAt)
                    .correlationId(text(root, "correlationId"))
                    .source(text(root, "source"))
                    .data(payload)
                    .build();

        } catch (Exception e) {
            log.error("Failed to deserialize EventEnvelope from topic {}: {}", topic, e.getMessage(), e);
            throw new RuntimeException("Failed to deserialize EventEnvelope from topic " + topic, e);
        }
    }

    private String text(ObjectNode node, String field) {
        JsonNode n = node.get(field);
        return (n == null || n.isNull()) ? null : n.asText();
    }
}
