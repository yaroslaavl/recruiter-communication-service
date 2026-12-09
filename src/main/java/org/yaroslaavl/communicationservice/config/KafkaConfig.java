package org.yaroslaavl.communicationservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import java.util.Map;

@Configuration
public class KafkaConfig {

    @Value("${kafka.topics.chat-creation-result}")
    private String chatCreationResultTopic;

    @Value("${kafka.topics.notification}")
    private String notificationTopic;

    @Value("${kafka.partitions}")
    private Integer numberOfPartitions;

    @Value("${kafka.replicas}")
    private Integer numberOfReplicas;

    @Bean
    NewTopic createNotificationTopic() {
        return TopicBuilder.name(notificationTopic)
                .replicas(numberOfReplicas)
                .partitions(numberOfPartitions)
                .configs(Map.of("min.insync.replicas", String.valueOf(1)))
                .build();
    }

    @Bean
    NewTopic createChatCreationResultTopic() {
        return TopicBuilder.name(chatCreationResultTopic)
                .replicas(numberOfReplicas)
                .partitions(numberOfPartitions)
                .configs(Map.of("min.insync.replicas", String.valueOf(1)))
                .build();
    }}
