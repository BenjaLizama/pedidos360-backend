package cl.pedidos360.ms_orders.controller;

import cl.pedidos360.ms_orders.config.KafkaLoadTestTopicConfig;
import cl.pedidos360.ms_orders.dto.events.SensorEventDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class LoadTestController {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @GetMapping("/start")
    public String startLoadTest(@RequestParam(defaultValue = "10000") int count) {
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < count; i++) {
            String sensorId = "sensor-" + (i % 5);
            SensorEventDTO event = new SensorEventDTO(
                    UUID.randomUUID(),
                    sensorId,
                    i,
                    20.0 + (i % 15) * 0.5,
                    "Payload-Voluminoso-Para-Llenar-Bytes-Y-Probar-Compresion-LZ4",
                    Instant.now()
            );

            try {
                String jsonPayload = objectMapper.writeValueAsString(event);
                kafkaTemplate.send(KafkaLoadTestTopicConfig.SENSOR_TOPIC, sensorId, jsonPayload);
            } catch (JacksonException e) {
                throw new IllegalStateException("Error serializando SensorEventDTO", e);
            }
        }

        kafkaTemplate.flush();
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        double throughput = duration > 0 ? count / (duration / 1000.0) : 0.0;

        log.info("[LOAD-TEST] Ráfaga completada | mensajes={} | duracionMs={} | throughput={} msg/s",
                count, duration, String.format("%.2f", throughput));

        return String.format(
                "Carga completada: %d eventos SensorEventDTO enviados en %d ms. Throughput: %.2f msg/sec",
                count, duration, throughput
        );
    }
}