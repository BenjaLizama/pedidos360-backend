package cl.pedidos360.ms_orders.consumer;

import cl.pedidos360.ms_orders.config.KafkaLoadTestTopicConfig;
import cl.pedidos360.ms_orders.dto.events.SensorEventDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class SlowConsumerTest {

    private final ObjectMapper objectMapper;
    private final AtomicLong processedCount = new AtomicLong(0);

    @KafkaListener(
            topics = KafkaLoadTestTopicConfig.SENSOR_TOPIC,
            groupId = "analytics-group",
            concurrency = "${app.kafka.sensor-concurrency:1}"
    )
    public void listen(
            String rawMessage,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition
    ) {
        try {
            SensorEventDTO event = objectMapper.readValue(rawMessage, SensorEventDTO.class);

            // Simulación de procesamiento pesado (10 ms = máx. 100 msg/s por consumidor)
            Thread.sleep(10);

            long count = processedCount.incrementAndGet();
            if (count % 500 == 0) {
                log.info(
                        "[SLOW-CONSUMER] Procesados={} | Hilo={} | Partición={} | Sensor={} | Seq={}",
                        count,
                        Thread.currentThread().getName(),
                        partition,
                        event.sensorId(),
                        event.sequenceNumber()
                );
            }
        } catch (JacksonException e) {
            log.error("[SLOW-CONSUMER] Payload inválido en sensor-topic: {}", rawMessage, e);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}