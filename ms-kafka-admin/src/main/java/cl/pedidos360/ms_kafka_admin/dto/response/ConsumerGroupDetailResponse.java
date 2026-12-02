package cl.pedidos360.ms_kafka_admin.dto.response;

import java.util.List;

public record ConsumerGroupDetailResponse(
        String groupId,
        String state,
        String coordinatorHost,
        int memberCount,
        List<MemberInfo> members
) {
    public record MemberInfo(
            String memberId,
            String clientId,
            String host,
            List<String> assignedPartitions
    ) {}
}
