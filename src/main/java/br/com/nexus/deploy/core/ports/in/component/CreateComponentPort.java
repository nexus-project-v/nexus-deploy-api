package br.com.nexus.deploy.core.ports.in.component;

import br.com.nexus.deploy.core.domain.component.ChangeComponent;

public interface CreateComponentPort {
    ChangeComponent save(ChangeComponent changeComponent);
}
