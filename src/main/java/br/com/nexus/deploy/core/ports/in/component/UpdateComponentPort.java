package br.com.nexus.deploy.core.ports.in.component;

import br.com.nexus.deploy.core.domain.component.ChangeComponent;

import java.util.UUID;

public interface UpdateComponentPort {
    ChangeComponent update(UUID id, ChangeComponent changeComponent);
}
