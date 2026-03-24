package br.com.nexus.deploy.application.event.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChangePreparedPayload {
    private UUID changeId;
    private String component;
    private String componentVersion;
    private String environment;
    private String changeType;
    private String changeStatus;
}
