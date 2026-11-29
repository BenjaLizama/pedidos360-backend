package cl.pedidos360.ms_orders.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String ORDERS_ACCEPTED_TOPIC = "orders.accepted";

    @Bean
    public NewTopic ordersAcceptedTopic() {
        return TopicBuilder.name(ORDERS_ACCEPTED_TOPIC)
                .partitions(3)
                .replicas(3)
                .build();
    }
}