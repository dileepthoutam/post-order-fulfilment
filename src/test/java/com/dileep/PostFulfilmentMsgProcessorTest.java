package com.dileep;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.impl.DefaultCamelContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostFulfilmentMsgProcessorTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldGenerateReceiptFileForTicketEvent() throws Exception {
        CamelContext camelContext = new DefaultCamelContext();
        camelContext.addRoutes(new ReceiptGenerationRoute(tempDir.toString()));
        camelContext.start();

        try {
            ProducerTemplate producerTemplate = camelContext.createProducerTemplate();
            PostFulfilmentMsgProcessor processor =
                    new PostFulfilmentMsgProcessor(producerTemplate, JsonSupport.objectMapper());

            processor.process("""
                    {
                      "id": "ticket-123",
                      "customerName": "Dileep",
                      "journeyName": "Hyderabad to Kochi",
                      "ticketType": "FLIGHT",
                      "status": "BOOKED",
                      "createdAt": "2026-05-25T10:15:30Z",
                      "updatedAt": "2026-05-25T10:20:30Z"
                    }
                    """, "ticket-flight");

            Path receiptFile = Files.list(tempDir)
                    .max(Comparator.comparing(path -> path.toFile().lastModified()))
                    .orElseThrow();

            String receiptContents = Files.readString(receiptFile);
            assertEquals("receipt-ticket-123.txt", receiptFile.getFileName().toString());
            assertTrue(receiptContents.contains("Customer: Dileep"));
            assertTrue(receiptContents.contains("Ticket Type: FLIGHT"));
            assertTrue(receiptContents.contains("Source Queue: ticket-flight"));
            assertTrue(receiptContents.contains("Status: BOOKED"));
        } finally {
            camelContext.stop();
        }
    }
}
