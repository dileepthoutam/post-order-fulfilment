package com.dileep;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class IncomingMsgListener implements AutoCloseable {

    private static final List<String> QUEUE_NAMES = List.of(
            "ticket-bus",
            "ticket-train",
            "ticket-flight",
            "ticket-movie"
    );

    private final PostFulfilmentMsgProcessor postFulfilmentMsgProcessor;
    private final FulfilmentProperties properties;
    private Connection connection;
    private Channel channel;

    public IncomingMsgListener(PostFulfilmentMsgProcessor postFulfilmentMsgProcessor, FulfilmentProperties properties) {
        this.postFulfilmentMsgProcessor = postFulfilmentMsgProcessor;
        this.properties = properties;
    }

    public void init() throws Exception {
        ConnectionFactory connectionFactory = new ConnectionFactory();
        connectionFactory.setHost(properties.getRabbitHost());
        connectionFactory.setPort(properties.getRabbitPort());

        connection = connectionFactory.newConnection();
        channel = connection.createChannel();

        for (String queueName : QUEUE_NAMES) {
            channel.queueDeclare(queueName, true, false, false, null);
            registerConsumer(queueName);
        }

        System.out.println(" [*] Waiting for ticket fulfilment messages.");
    }

    private void registerConsumer(String queueName) throws IOException {
        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String message = new String(delivery.getBody(), StandardCharsets.UTF_8);
            System.out.println(" [x] Received from " + queueName + " -> " + message);
            postFulfilmentMsgProcessor.process(message, queueName);
        };

        channel.basicConsume(queueName, true, deliverCallback, consumerTag -> { });
    }

    @Override
    public void close() throws Exception {
        if (channel != null && channel.isOpen()) {
            channel.close();
        }
        if (connection != null && connection.isOpen()) {
            connection.close();
        }
    }
}
