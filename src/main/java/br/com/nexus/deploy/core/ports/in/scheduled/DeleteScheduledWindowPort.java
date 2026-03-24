package br.com.nexus.deploy.core.ports.in.scheduled;

import java.util.UUID;

public interface DeleteScheduledWindowPort {
    boolean remove(UUID id);
}
