package br.com.nexus.deploy.application.event.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class EventEnvelope<T> {

    private String eventId;
    private String eventType;
    private String version;
    private Instant occurredAt;

    private String correlationId; // 🔥 chave de rastreio
    private String source;        // quem gerou

    private T data;
}