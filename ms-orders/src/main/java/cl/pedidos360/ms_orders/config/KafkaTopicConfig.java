package cl.pedidos360.ms_orders.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String ORDERS_ACCEPTED_TOPIC = "orders.accepted";
    public static final String SENSOR_TOPIC = "sensor-topic";

    @Bean
    public NewTopic ordersAcceptedTopic() {
        return TopicBuilder.name(ORDERS_ACCEPTED_TOPIC)
                .partitions(3)
                .replicas(3)
                .build();
    }

    @Bean
    public NewTopic sensorTopic() {
        return TopicBuilder.name(SENSOR_TOPIC)
                .partitions(5)
                .replicas(3)
                .config(TopicConfig.RETENTION_MS_CONFIG, "3600000")       // 1 hora
                .config(TopicConfig.RETENTION_BYTES_CONFIG, "104857600")  // 100 MB
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .build();
    }
}