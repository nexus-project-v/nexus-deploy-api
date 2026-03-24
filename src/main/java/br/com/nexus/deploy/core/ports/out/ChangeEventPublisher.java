package br.com.nexus.deploy.core.ports.out;

import br.com.nexus.deploy.application.event.dto.ChangePreparedPayload;
import br.com.nexus.deploy.application.event.dto.EventEnvelope;

public interface ChangeEventPublisher {
    void publish(EventEnvelope<ChangePreparedPayload> originalEvent, String changeStatus);
}
