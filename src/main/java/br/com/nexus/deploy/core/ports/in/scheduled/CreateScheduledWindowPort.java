package br.com.nexus.deploy.core.ports.in.scheduled;

import br.com.nexus.deploy.core.domain.schedule.ScheduledWindow;

public interface CreateScheduledWindowPort {
    ScheduledWindow save(ScheduledWindow scheduledWindow);
}
