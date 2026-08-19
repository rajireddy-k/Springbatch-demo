package com.example.batch.event.publisher;

import com.example.batch.model.CustomerDataEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.kafka.core.KafkaTemplate;

public class CustomerDataEventPublisher implements ItemWriter<Chunk> {

    private final KafkaTemplate<String, String> kafkaTemplate;
    ObjectMapper objectMapper = new ObjectMapper();

    public CustomerDataEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(String topic, String message) {
        kafkaTemplate.send(topic, message);
    }

    @Override
    public void write(Chunk chunk) throws Exception {
        for (Object item : chunk) {
            if (item instanceof CustomerDataEvent) {
                CustomerDataEvent event = (CustomerDataEvent) item;
                String message = "Event Type: " + event.getEventType() + ", Customer: " + event.getCustomer();
                sendMessage("customer-data-events", message);
            }
        }
    }
}
