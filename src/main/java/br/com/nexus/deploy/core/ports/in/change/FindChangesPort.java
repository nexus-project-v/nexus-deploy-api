package br.com.nexus.deploy.core.ports.in.change;

import br.com.nexus.deploy.core.domain.change.Change;

import java.util.List;

public interface FindChangesPort {
    List<Change> findAll();
}
