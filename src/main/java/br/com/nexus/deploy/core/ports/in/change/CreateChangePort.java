package br.com.nexus.deploy.core.ports.in.change;

import br.com.nexus.deploy.core.domain.change.Change;

public interface CreateChangePort {
    Change save(Change change);
}
