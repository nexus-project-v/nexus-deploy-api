package br.com.nexus.deploy.application.event;

import br.com.nexus.deploy.application.event.dto.ChangePreparedPayload;
import br.com.nexus.deploy.application.event.dto.EventEnvelope;
import br.com.nexus.deploy.core.ports.out.ChangeEventPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
public class DeployEventPublisher implements ChangeEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public DeployEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(EventEnvelope<ChangePreparedPayload> originalEvent, String changeStatus) {

        var payload = originalEvent.getData();

        log.info("Publicando evento de deploy: changeId={}, changeStatus={}, correlationId={}, topic={}",
                payload.getChangeId(),
                changeStatus,
                originalEvent.getCorrelationId(),
                "deploy-finished.v1");

        var result = Map.of(
                "changeId", payload.getChangeId(),
                "changeStatus", changeStatus
        );

        EventEnvelope<Object> response = EventEnvelope.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("DEPLOY_FINISHED")
                .version("v1")
                .occurredAt(Instant.now())
                .correlationId(originalEvent.getCorrelationId())
                .source("deploy-service")
                .data(result)
                .build();

        try {
            kafkaTemplate.send("deploy-finished.v1", payload.getChangeId().toString(), response);
            log.info("Evento publicado com sucesso: eventId={}, changeId={}, changeStatus={}, correlationId={}",
                    response.getEventId(),
                    payload.getChangeId(),
                    changeStatus,
                    response.getCorrelationId());
        } catch (Exception e) {
            log.error("Erro ao publicar evento Kafka: changeId={}, changeStatus={}, correlationId={}, error={}",
                    payload.getChangeId(),
                    changeStatus,
                    originalEvent.getCorrelationId(),
                    e.getMessage(), e);
            throw e;
        }
    }
}