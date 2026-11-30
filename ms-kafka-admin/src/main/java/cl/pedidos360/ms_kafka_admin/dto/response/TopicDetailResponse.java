package cl.pedidos360.ms_kafka_admin.dto.response;

import java.util.List;
import java.util.Map;

public record TopicDetailResponse(
        String name,
        boolean internal,
        int partitionCount,
        int replicationFactor,
        List<PartitionInfo> partitions,
        Map<String, String> customConfigs
) {
    public record PartitionInfo(
            int partition,
            int leaderId,
            List<Integer> replicas,
            List<Integer> isr
    ) {}
}
