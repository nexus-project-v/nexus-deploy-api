package br.com.nexus.deploy.core.ports.in.component;

import br.com.nexus.deploy.core.domain.component.ChangeComponent;

import java.util.List;

public interface FindComponentPort {
    List<ChangeComponent> findAll();
}
