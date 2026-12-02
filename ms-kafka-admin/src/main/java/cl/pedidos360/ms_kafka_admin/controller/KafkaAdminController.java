package cl.pedidos360.ms_kafka_admin.controller;

import cl.pedidos360.ms_kafka_admin.dto.request.CreateTopicRequest;
import cl.pedidos360.ms_kafka_admin.dto.request.UpdatePartitionsRequest;
import cl.pedidos360.ms_kafka_admin.dto.request.UpdateTopicConfigsRequest;
import cl.pedidos360.ms_kafka_admin.dto.response.ConsumerGroupDetailResponse;
import cl.pedidos360.ms_kafka_admin.dto.response.TopicDetailResponse;
import cl.pedidos360.ms_kafka_admin.dto.response.TopicSummaryResponse;
import cl.pedidos360.ms_kafka_admin.service.KafkaAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class KafkaAdminController {

    private final KafkaAdminService adminService;

    @GetMapping("/topics")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<TopicSummaryResponse>> listTopics(
            @RequestParam(defaultValue = "false") boolean includeInternal) {
        return ResponseEntity.ok(adminService.listTopics(includeInternal));
    }

    @GetMapping("/topics/{name}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<TopicDetailResponse> describeTopic(@PathVariable String name) {
        return ResponseEntity.ok(adminService.describeTopic(name));
    }

    @PostMapping("/topics")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> createTopic(@Valid @RequestBody CreateTopicRequest request) {
        adminService.createTopic(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PatchMapping("/topics/{name}/partitions")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> increasePartitions(
            @PathVariable String name,
            @Valid @RequestBody UpdatePartitionsRequest request) {
        adminService.increasePartitions(name, request);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/topics/{name}/configs")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> updateTopicConfigs(
            @PathVariable String name,
            @Valid @RequestBody UpdateTopicConfigsRequest request) {
        adminService.updateTopicConfigs(name, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/topics/{name}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> deleteTopic(@PathVariable String name) {
        adminService.deleteTopic(name);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/consumer-groups")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<String>> listConsumerGroups() {
        return ResponseEntity.ok(adminService.listConsumerGroups());
    }

    @GetMapping("/consumer-groups/{groupId}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ConsumerGroupDetailResponse> describeConsumerGroup(@PathVariable String groupId) {
        return ResponseEntity.ok(adminService.describeConsumerGroup(groupId));
    }

    @DeleteMapping("/consumer-groups/{groupId}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> deleteConsumerGroup(@PathVariable String groupId) {
        adminService.deleteConsumerGroup(groupId);
        return ResponseEntity.noContent().build();
    }
}