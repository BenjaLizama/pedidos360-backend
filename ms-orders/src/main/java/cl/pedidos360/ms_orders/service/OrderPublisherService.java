package cl.pedidos360.ms_orders.service;

import cl.pedidos360.ms_orders.config.KafkaTopicConfig;
import cl.pedidos360.ms_orders.config.RabbitMQConfig;
import cl.pedidos360.ms_orders.dto.events.OrderAcceptedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderPublisherService {

    private final RabbitTemplate rabbitTemplate;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishOrderAccepted(OrderAcceptedEvent event) {
        log.info(
                "Publicando order.accepted | eventId={} | orderId={}",
                event.eventId(),
                event.orderId()
        );

        // 1. Publicación en RabbitMQ (Notificaciones y Auditoría)
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDERS_EXCHANGE,
                RabbitMQConfig.ORDERS_ROUTING_KEY,
                event
        );

        // 2. Publicación en Apache Kafka (Descuento de inventario en ms-catalog)
        try {
            String payload = objectMapper.writeValueAsString(event);
            String key = event.orderId().toString();

            kafkaTemplate.send(KafkaTopicConfig.ORDERS_ACCEPTED_TOPIC, key, payload)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Error publicando en Kafka | eventId={} | orderId={}",
                                    event.eventId(), event.orderId(), ex);
                        } else {
                            log.info("Evento enviado a Kafka | topic={} | partition={} | offset={} | orderId={}",
                                    result.getRecordMetadata().topic(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset(),
                                    event.orderId());
                        }
                    });
        } catch (JacksonException e) {
            throw new IllegalStateException("Error serializando OrderAcceptedEvent para Kafka", e);
        }
    }
}