package com.dileep;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;

public class ReceiptGenerationRoute extends RouteBuilder {

    private final String receiptOutputDirectory;
    private final ReceiptGenerator receiptGenerator = new ReceiptGenerator();

    public ReceiptGenerationRoute(String receiptOutputDirectory) {
        this.receiptOutputDirectory = receiptOutputDirectory;
    }

    @Override
    public void configure() {
        from("direct:generate-receipt")
                .routeId("generate-receipt")
                .process(exchange -> {
                    TicketEvent ticketEvent = exchange.getMessage().getBody(TicketEvent.class);
                    String sourceQueue = exchange.getMessage().getHeader("sourceQueue", String.class);
                    ReceiptDocument receiptDocument = receiptGenerator.generate(ticketEvent, sourceQueue);
                    exchange.getMessage().setHeader(Exchange.FILE_NAME, receiptDocument.getFileName());
                    exchange.getMessage().setBody(receiptDocument.getContents());
                })
                .to("file:" + receiptOutputDirectory + "?fileExist=Override&autoCreate=true");
    }
}
