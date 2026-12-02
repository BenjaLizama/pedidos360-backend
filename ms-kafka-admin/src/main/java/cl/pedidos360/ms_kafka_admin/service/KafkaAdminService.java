package cl.pedidos360.ms_kafka_admin.service;

import cl.pedidos360.ms_kafka_admin.dto.request.CreateTopicRequest;
import cl.pedidos360.ms_kafka_admin.dto.request.UpdatePartitionsRequest;
import cl.pedidos360.ms_kafka_admin.dto.request.UpdateTopicConfigsRequest;
import cl.pedidos360.ms_kafka_admin.dto.response.ConsumerGroupDetailResponse;
import cl.pedidos360.ms_kafka_admin.dto.response.TopicDetailResponse;
import cl.pedidos360.ms_kafka_admin.dto.response.TopicSummaryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.*;
import org.apache.kafka.common.Node;
import org.apache.kafka.common.config.ConfigResource;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaAdminService {

    private final AdminClient adminClient;

    public List<TopicSummaryResponse> listTopics(boolean includeInternal) {
        try {
            ListTopicsOptions options = new ListTopicsOptions().listInternal(includeInternal);
            return adminClient.listTopics(options).listings().get().stream()
                    .map(t -> new TopicSummaryResponse(t.name(), t.isInternal()))
                    .sorted(Comparator.comparing(TopicSummaryResponse::name))
                    .toList();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operación interrumpida al listar tópicos", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Error al listar tópicos de Kafka: " + e.getCause().getMessage(), e);
        }
    }

    public TopicDetailResponse describeTopic(String topicName) {
        try {
            TopicDescription desc = adminClient.describeTopics(List.of(topicName))
                    .allTopicNames().get().get(topicName);

            ConfigResource resource = new ConfigResource(ConfigResource.Type.TOPIC, topicName);
            Config config = adminClient.describeConfigs(List.of(resource)).all().get().get(resource);

            Map<String, String> customConfigs = config.entries().stream()
                    .filter(entry -> entry.source() == ConfigEntry.ConfigSource.DYNAMIC_TOPIC_CONFIG
                            || entry.name().startsWith("retention.")
                            || entry.name().equals("cleanup.policy")
                            || entry.name().equals("min.insync.replicas"))
                    .collect(Collectors.toMap(ConfigEntry::name, ConfigEntry::value, (a, b) -> b, TreeMap::new));

            List<TopicDetailResponse.PartitionInfo> partitions = desc.partitions().stream()
                    .map(p -> new TopicDetailResponse.PartitionInfo(
                            p.partition(),
                            p.leader() != null ? p.leader().id() : -1,
                            p.replicas().stream().map(Node::id).toList(),
                            p.isr().stream().map(Node::id).toList()
                    ))
                    .toList();

            int replicationFactor = desc.partitions().isEmpty() ? 0 : desc.partitions().get(0).replicas().size();

            return new TopicDetailResponse(
                    desc.name(),
                    desc.isInternal(),
                    desc.partitions().size(),
                    replicationFactor,
                    partitions,
                    customConfigs
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operación interrumpida al inspeccionar tópico", e);
        } catch (ExecutionException e) {
            throw new IllegalArgumentException("No se pudo inspeccionar el tópico '" + topicName + "': " + e.getCause().getMessage(), e);
        }
    }

    public void createTopic(CreateTopicRequest request) {
        try {
            NewTopic newTopic = new NewTopic(request.name(), request.partitions(), request.replicationFactor());
            if (request.configs() != null && !request.configs().isEmpty()) {
                newTopic.configs(request.configs());
            }
            adminClient.createTopics(List.of(newTopic)).all().get();
            log.info("[KAFKA-ADMIN] Tópico creado | name={} | partitions={} | replication={}",
                    request.name(), request.partitions(), request.replicationFactor());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operación interrumpida al crear tópico", e);
        } catch (ExecutionException e) {
            throw new IllegalArgumentException("Error al crear el tópico '" + request.name() + "': " + e.getCause().getMessage(), e);
        }
    }

    public void increasePartitions(String topicName, UpdatePartitionsRequest request) {
        try {
            Map<String, NewPartitions> update = Map.of(topicName, NewPartitions.increaseTo(request.totalPartitions()));
            adminClient.createPartitions(update).all().get();
            log.info("[KAFKA-ADMIN] Particiones ampliadas | topic={} | totalPartitions={}",
                    topicName, request.totalPartitions());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operación interrumpida al ampliar particiones", e);
        } catch (ExecutionException e) {
            throw new IllegalArgumentException("Error al modificar particiones de '" + topicName + "': " + e.getCause().getMessage(), e);
        }
    }

    public void updateTopicConfigs(String topicName, UpdateTopicConfigsRequest request) {
        try {
            ConfigResource resource = new ConfigResource(ConfigResource.Type.TOPIC, topicName);
            List<AlterConfigOp> ops = request.configs().entrySet().stream()
                    .map(e -> new AlterConfigOp(new ConfigEntry(e.getKey(), e.getValue()), AlterConfigOp.OpType.SET))
                    .toList();

            adminClient.incrementalAlterConfigs(Map.of(resource, ops)).all().get();
            log.info("[KAFKA-ADMIN] Configuraciones actualizadas | topic={} | configs={}", topicName, request.configs());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operación interrumpida al actualizar configuraciones", e);
        } catch (ExecutionException e) {
            throw new IllegalArgumentException("Error al actualizar configuraciones de '" + topicName + "': " + e.getCause().getMessage(), e);
        }
    }

    public void deleteTopic(String topicName) {
        try {
            adminClient.deleteTopics(List.of(topicName)).all().get();
            log.info("[KAFKA-ADMIN] Tópico eliminado | topic={}", topicName);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operación interrumpida al eliminar tópico", e);
        } catch (ExecutionException e) {
            throw new IllegalArgumentException("Error al eliminar el tópico '" + topicName + "': " + e.getCause().getMessage(), e);
        }
    }

    public List<String> listConsumerGroups() {
        try {
            return adminClient.listGroups(ListGroupsOptions.forConsumerGroups())
                    .all().get().stream()
                    .map(GroupListing::groupId)
                    .sorted()
                    .toList();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operación interrumpida al listar consumer groups", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Error al listar consumer groups: " + e.getCause().getMessage(), e);
        }
    }

    public ConsumerGroupDetailResponse describeConsumerGroup(String groupId) {
        try {
            ConsumerGroupDescription desc = adminClient.describeConsumerGroups(List.of(groupId))
                    .all().get().get(groupId);

            List<ConsumerGroupDetailResponse.MemberInfo> members = desc.members().stream()
                    .map(m -> new ConsumerGroupDetailResponse.MemberInfo(
                            m.consumerId(),
                            m.clientId(),
                            m.host(),
                            m.assignment().topicPartitions().stream()
                                    .map(tp -> tp.topic() + "-" + tp.partition())
                                    .sorted()
                                    .toList()
                    ))
                    .toList();

            return new ConsumerGroupDetailResponse(
                    desc.groupId(),
                    desc.groupState().toString(),
                    desc.coordinator() != null ? desc.coordinator().host() + ":" + desc.coordinator().port() : "N/A",
                    members.size(),
                    members
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operación interrumpida al inspeccionar consumer group", e);
        } catch (ExecutionException e) {
            throw new IllegalArgumentException("Error al inspeccionar consumer group '" + groupId + "': " + e.getCause().getMessage(), e);
        }
    }

    public void deleteConsumerGroup(String groupId) {
        try {
            adminClient.deleteConsumerGroups(List.of(groupId)).all().get();
            log.info("[KAFKA-ADMIN] Consumer group eliminado | groupId={}", groupId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operación interrumpida al eliminar consumer group", e);
        } catch (ExecutionException e) {
            throw new IllegalArgumentException("Error al eliminar consumer group '" + groupId + "': " + e.getCause().getMessage(), e);
        }
    }
}