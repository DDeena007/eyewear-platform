package com.deena.eyewear.inventory.messaging;

import com.deena.eyewear.events.Topics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * @author Deena
 */
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic inventoryResultTopic() {
        return TopicBuilder.name(Topics.INVENTORY_RESULT).partitions(3).replicas(1).build();
    }
}
