package br.com.nexus.deploy.core.ports.in.component;

import java.util.UUID;

public interface DeleteComponentPort {
    boolean remove(UUID id);
}
