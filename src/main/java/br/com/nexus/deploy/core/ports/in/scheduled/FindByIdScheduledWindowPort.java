package br.com.nexus.deploy.core.ports.in.scheduled;

import br.com.nexus.deploy.core.domain.schedule.ScheduledWindow;

import java.util.UUID;

public interface FindByIdScheduledWindowPort {
    ScheduledWindow findById(UUID id);
}
