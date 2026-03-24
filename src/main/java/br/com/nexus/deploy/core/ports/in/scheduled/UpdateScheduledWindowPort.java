package br.com.nexus.deploy.core.ports.in.scheduled;

import br.com.nexus.deploy.core.domain.schedule.ScheduledWindow;

import java.util.UUID;

public interface UpdateScheduledWindowPort {
    ScheduledWindow update(UUID id, ScheduledWindow scheduledWindow);
}
