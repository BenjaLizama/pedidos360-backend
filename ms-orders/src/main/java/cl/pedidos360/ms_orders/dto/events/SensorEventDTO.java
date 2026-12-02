package cl.pedidos360.ms_orders.dto.events;

import java.time.Instant;
import java.util.UUID;

public record SensorEventDTO(
        UUID eventId,
        String sensorId,
        int sequenceNumber,
        double temperature,
        String payload,
        Instant timestamp
) {
}