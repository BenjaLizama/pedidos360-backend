package cl.pedidos360.ms_catalog.consumer;

import cl.pedidos360.ms_catalog.config.RabbitMQConfig;
import cl.pedidos360.ms_catalog.dto.events.OrderAcceptedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderAcceptedConsumer {

    @RabbitListener(queues = RabbitMQConfig.MAIN_QUEUE)
    public void consume(OrderAcceptedEvent event) {
        if (event == null || event.eventId() == null || event.orderId() == null) {
            throw new IllegalArgumentException("El evento order.accepted recibido en RabbitMQ es nulo o incompleto.");
        }

        if (event.items() == null || event.items().isEmpty()) {
            throw new IllegalArgumentException("El evento order.accepted recibido en RabbitMQ no contiene productos.");
        }

        log.info(
                "[RABBITMQ - AUDITORÍA CATÁLOGO] Orden aceptada registrada | eventId={} | orderId={} | items={}",
                event.eventId(),
                event.orderId(),
                event.items().size()
        );
    }
}