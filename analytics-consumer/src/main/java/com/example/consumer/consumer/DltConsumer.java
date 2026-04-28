package com.example.consumer.consumer;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DltConsumer {

    @KafkaListener(topics = "order-events-dlt", groupId = "dlt-group")
    public void handleDeadLetter(ConsumerRecord<String, Object> record) {
        log.error("DLT: received failed order event. key={}, value={}, partition={}, offset={}",
            record.key(),
            record.value(),
            record.partition(),
            record.offset()
        );
    }
}
