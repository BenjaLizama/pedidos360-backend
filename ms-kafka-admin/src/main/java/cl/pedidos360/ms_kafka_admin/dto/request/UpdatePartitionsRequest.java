package cl.pedidos360.ms_kafka_admin.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record UpdatePartitionsRequest(
        @Min(value = 1, message = "El total de particiones debe ser al menos 1")
        @Max(value = 50, message = "Máximo 50 particiones")
        int totalPartitions
) {
}