package cl.pedidos360.ms_catalog.consumer;

import cl.pedidos360.ms_catalog.dto.events.OrderAcceptedEvent;
import cl.pedidos360.ms_catalog.dto.request.ProductStockReductionItemRequest;
import cl.pedidos360.ms_catalog.service.impl.OrderEventProcessingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderAcceptedKafkaConsumer {

    private final OrderEventProcessingService orderEventProcessingService;
    private final ObjectMapper objectMapper;

    @RetryableTopic(
            attempts = "3",
            backOff = @BackOff(delay = 2000, multiplier = 2.0),
            dltTopicSuffix = "-dlt"
    )
    @KafkaListener(topics = "orders.accepted", groupId = "ms-catalog-group")
    public void consume(String rawMessage) {
        OrderAcceptedEvent event;
        try {
            event = objectMapper.readValue(rawMessage, OrderAcceptedEvent.class);
        } catch (JacksonException e) {
            log.error("[KAFKA] Error deserializando JSON recibido: {}", rawMessage, e);
            throw new IllegalArgumentException("El payload recibido desde Kafka no es un JSON válido.", e);
        }

        if (event == null || event.eventId() == null || event.orderId() == null) {
            throw new IllegalArgumentException("El evento order.accepted recibido desde Kafka es nulo o incompleto.");
        }

        if (event.items() == null || event.items().isEmpty()) {
            throw new IllegalArgumentException("El evento order.accepted recibido desde Kafka no contiene productos.");
        }

        log.info(
                "[KAFKA] Evento order.accepted recibido | eventId={} | orderId={}",
                event.eventId(),
                event.orderId()
        );

        List<ProductStockReductionItemRequest> items = event.items().stream()
                .map(item -> {
                    if (item == null || item.productId() == null) {
                        throw new IllegalArgumentException("El evento contiene un producto o productId nulo.");
                    }
                    if (item.quantity() <= 0) {
                        throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
                    }
                    return new ProductStockReductionItemRequest(
                            item.productId(),
                            item.quantity()
                    );
                })
                .toList();

        orderEventProcessingService.process(event, items);

        log.info(
                "[KAFKA] Procesamiento de order.accepted finalizado | eventId={} | orderId={}",
                event.eventId(),
                event.orderId()
        );
    }
}