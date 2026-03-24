package br.com.nexus.deploy.core.ports.in.change;

import br.com.nexus.deploy.core.domain.change.Change;

import java.util.UUID;

public interface UpdateChangePort {
    Change update(UUID id, Change change);
    Change updateStatusById(UUID transactionId, String status);

    Change updateStatus(UUID changeId, String changeStatus);
}
