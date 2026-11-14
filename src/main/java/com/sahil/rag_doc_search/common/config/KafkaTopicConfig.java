package com.sahil.rag_doc_search.common.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig{
    @Value("${kafka.partitions}")
    private int partitions;

    @Value("${kafka.replicas}")
    private int replicas;

    @Bean
    public NewTopic documentCreatedTopic(@Value("${kafka.topics.document-created}") String name){
        return TopicBuilder.name(name)
                .partitions(partitions)
                .replicas(replicas)
                .config("retention.ms", String.valueOf(7L * 24 * 60 *60 * 1000)) //7 days
                .build();
    }

    @Bean
    public NewTopic documentCreatedDltTopic(@Value("${kafka.topics.document-created-dlt}") String name){
        return TopicBuilder.name(name)
                .partitions(partitions)
                .replicas(replicas)
                .config("retention.ms", String.valueOf(30L * 24 * 60 *60 * 1000)) //30 days
                .build();
    }
}
