package br.com.nexus.deploy.core.service;

import br.com.nexus.deploy.application.event.dto.ChangePreparedPayload;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DeploySimulator {
    public boolean deploy(ChangePreparedPayload payload) {

        log.info("Iniciando deploy: changeId={}, component={}, componentVersion={}, environment={}, changeType={}",
                payload.getChangeId(),
                payload.getComponent(),
                payload.getComponentVersion(),
                payload.getEnvironment(),
                payload.getChangeType());

        try {
            Thread.sleep(3000);

            boolean success = Math.random() > 0.3;

            if (success) {
                log.info("Deploy concluído com sucesso: changeId={}, component={}, environment={}",
                        payload.getChangeId(),
                        payload.getComponent(),
                        payload.getEnvironment());
            } else {
                log.error("Falha no deploy: changeId={}, component={}, environment={}",
                        payload.getChangeId(),
                        payload.getComponent(),
                        payload.getEnvironment());
            }

            return success;

        } catch (InterruptedException e) {
            log.error("Deploy interrompido inesperadamente: changeId={}, component={}, error={}",
                    payload.getChangeId(),
                    payload.getComponent(),
                    e.getMessage(), e);
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}
