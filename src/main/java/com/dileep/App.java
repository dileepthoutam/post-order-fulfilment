package com.dileep;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.impl.DefaultCamelContext;

public class App {
    public static void main(String[] args) throws Exception {
        FulfilmentProperties properties = new FulfilmentProperties();
        CamelContext camelContext = new DefaultCamelContext();
        camelContext.addRoutes(new ReceiptGenerationRoute(properties.getReceiptOutputDir()));
        camelContext.start();

        ProducerTemplate producerTemplate = camelContext.createProducerTemplate();
        PostFulfilmentMsgProcessor postFulfilmentMsgProcessor =
                new PostFulfilmentMsgProcessor(producerTemplate, JsonSupport.objectMapper());
        IncomingMsgListener incomingMsgListener = new IncomingMsgListener(postFulfilmentMsgProcessor, properties);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                incomingMsgListener.close();
                camelContext.stop();
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        }));

        incomingMsgListener.init();
        Thread.currentThread().join();
    }
}
