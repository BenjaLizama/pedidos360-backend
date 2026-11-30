package cl.pedidos360.ms_kafka_admin.dto.request;

import jakarta.validation.constraints.NotEmpty;

import java.util.Map;

public record UpdateTopicConfigsRequest(
        @NotEmpty(message = "Debe enviar al menos una configuración (ej. retention.ms, retention.bytes, cleanup.policy)")
        Map<String, String> configs
) {
}
