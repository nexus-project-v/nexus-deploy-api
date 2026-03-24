package br.com.nexus.deploy.core.ports.in.change;

import br.com.nexus.deploy.core.domain.change.Change;

import java.util.UUID;

public interface FindByIdChangePort {
    Change findById(UUID id);
}
