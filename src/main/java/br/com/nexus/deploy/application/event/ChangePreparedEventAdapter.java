package br.com.nexus.deploy.application.event;

import br.com.nexus.deploy.application.event.dto.ChangePreparedPayload;
import br.com.nexus.deploy.application.event.dto.EventEnvelope;
import br.com.nexus.deploy.core.service.DeployUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ChangePreparedEventAdapter {

    private final DeployUseCase deployUseCase;

    public ChangePreparedEventAdapter(DeployUseCase deployUseCase) {
        this.deployUseCase = deployUseCase;
    }

    @KafkaListener(topics = "orders.ready-for-production.v1", groupId = "order-service", containerFactory = "kafkaListenerContainerFactory")
    public void consumer(EventEnvelope<ChangePreparedPayload> envelope) {
        log.info("Evento Kafka recebido: eventId={}, eventType={}, correlationId={}, source={}, version={}",
                envelope.getEventId(),
                envelope.getEventType(),
                envelope.getCorrelationId(),
                envelope.getSource(),
                envelope.getVersion());

        try {
            deployUseCase.execute(envelope);
            log.info("Evento processado com sucesso: eventId={}, correlationId={}",
                    envelope.getEventId(),
                    envelope.getCorrelationId());
        } catch (Exception e) {
            log.error("Erro ao processar evento Kafka: eventId={}, eventType={}, correlationId={}, error={}",
                    envelope.getEventId(),
                    envelope.getEventType(),
                    envelope.getCorrelationId(),
                    e.getMessage(), e);
            throw e;
        }
    }
}
