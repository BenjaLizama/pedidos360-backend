package cl.pedidos360.ms_kafka_admin.dto.response;

public record TopicSummaryResponse(
        String name,
        boolean internal
) {
}
