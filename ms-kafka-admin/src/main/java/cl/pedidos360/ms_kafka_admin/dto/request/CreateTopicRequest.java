package cl.pedidos360.ms_kafka_admin.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public record CreateTopicRequest(
        @NotBlank(message = "El nombre del tópico es obligatorio")
        String name,

        @Min(value = 1, message = "Debe tener al menos 1 partición")
        @Max(value = 50, message = "Máximo 50 particiones")
        int partitions,

        @Min(value = 1, message = "Factor de replicación mínimo 1")
        @Max(value = 3, message = "El clúster tiene 3 brokers, replicación máxima 3")
        short replicationFactor,

        Map<String, String> configs
) {
}
