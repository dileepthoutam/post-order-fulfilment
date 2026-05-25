package com.dileep;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.camel.ProducerTemplate;

import java.util.Map;

public class PostFulfilmentMsgProcessor {

    private final ProducerTemplate producerTemplate;
    private final ObjectMapper objectMapper;

    public PostFulfilmentMsgProcessor(ProducerTemplate producerTemplate, ObjectMapper objectMapper) {
        this.producerTemplate = producerTemplate;
        this.objectMapper = objectMapper;
    }

    public void process(String msg, String sourceQueue) {
        try {
            TicketEvent ticketEvent = objectMapper.readValue(msg, TicketEvent.class);
            producerTemplate.sendBodyAndHeaders(
                    "direct:generate-receipt",
                    ticketEvent,
                    Map.of("sourceQueue", sourceQueue)
            );
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to process fulfilment message from " + sourceQueue, exception);
        }
    }
}
