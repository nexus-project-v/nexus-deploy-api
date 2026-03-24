package br.com.nexus.deploy.core.service;

import br.com.nexus.deploy.application.event.DeployEventPublisher;
import br.com.nexus.deploy.application.event.dto.ChangePreparedPayload;
import br.com.nexus.deploy.application.event.dto.EventEnvelope;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DeployUseCase {
    private final ChangeValidator validator;
    private final DeploySimulator simulator;
    private final DeployEventPublisher publisher;

    public DeployUseCase(ChangeValidator validator, DeploySimulator simulator, DeployEventPublisher publisher) {
        this.validator = validator;
        this.simulator = simulator;
        this.publisher = publisher;
    }

    public void execute(EventEnvelope<ChangePreparedPayload> envelope) {

        log.info("Iniciando processamento do evento: eventId={}, eventType={}, correlationId={}, source={}",
                envelope.getEventId(),
                envelope.getEventType(),
                envelope.getCorrelationId(),
                envelope.getSource());

        ChangePreparedPayload payload = envelope.getData();

        boolean validate = validator.validate(payload);
        if (!validate) {
            log.warn("Mudança rejeitada na validação: changeId={}, component={}, environment={}, changeType={}",
                    payload.getChangeId(),
                    payload.getComponent(),
                    payload.getEnvironment(),
                    payload.getChangeType());
            publisher.publish(envelope, ChangeStatus.REJECTED.name());
            return;
        }

        log.info("Mudança validada com sucesso: changeId={}, component={}, environment={}",
                payload.getChangeId(),
                payload.getComponent(),
                payload.getEnvironment());
        publisher.publish(envelope, ChangeStatus.VALIDATED.name());

        boolean success = simulator.deploy(payload);
        if (success) {
            log.info("Deploy realizado com sucesso, publicando status: changeId={}, component={}, environment={}",
                    payload.getChangeId(),
                    payload.getComponent(),
                    payload.getEnvironment());
            publisher.publish(envelope, ChangeStatus.PREPARED_FOR_DEPLOY.name());
            publisher.publish(envelope, ChangeStatus.DEPLOYED.name());
        } else {
            log.error("Falha no deploy, iniciando rollback: changeId={}, component={}, environment={}",
                    payload.getChangeId(),
                    payload.getComponent(),
                    payload.getEnvironment());
            publisher.publish(envelope, ChangeStatus.ROLLBACK.name());
        }

        log.info("Processamento do evento finalizado: eventId={}, changeId={}",
                envelope.getEventId(),
                payload.getChangeId());
    }

}
