package br.com.nexus.deploy.core.service;

import br.com.nexus.deploy.application.event.dto.ChangePreparedPayload;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ChangeValidator {

    public boolean validate(ChangePreparedPayload payload) {

        log.info("Iniciando validação da mudança: changeId={}, component={}, environment={}, changeType={}",
                payload.getChangeId(),
                payload.getComponent(),
                payload.getEnvironment(),
                payload.getChangeType());

        if (payload.getChangeId() == null) {
            log.error("Validação falhou: changeId é obrigatório");
            throw new RuntimeException("changeId obrigatório");
        }

        if (payload.getComponent() == null) {
            log.error("Validação falhou: component é obrigatório. changeId={}", payload.getChangeId());
            throw new RuntimeException("component obrigatório");
        }

        if ("PROD".equals(payload.getEnvironment())
                && !"NORMAL".equals(payload.getChangeType())
                && !"EMERGENCY".equals(payload.getChangeType())) {

            log.error("Validação falhou: changeType inválido para PROD. changeId={}, changeType={}",
                    payload.getChangeId(), payload.getChangeType());
            throw new RuntimeException("Mudança inválida para PROD");
        }

        log.info("Validação concluída com sucesso: changeId={}", payload.getChangeId());
        return true;
    }
}
