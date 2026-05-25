package com.dileep;

import java.util.Map;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;

public class IncomingMsgListener {
    private static final String QUEUE_NAME = "post-order-fulfilment-queue";

    private PostFulfilmentMsgProcessor postFulfilmentMsgProcessor;

    public IncomingMsgListener(PostFulfilmentMsgProcessor postFulfilmentMsgProcessor) {
        this.postFulfilmentMsgProcessor = postFulfilmentMsgProcessor;
    }

    public void init() throws Exception {
        ConnectionFactory cf = new ConnectionFactory();
        cf.setHost("localhost");
        Connection conn = cf.newConnection();
        Channel ch = conn.createChannel();

        Map<String, Object> args = Map.of("x-queue-type", "quorum");
        ch.queueDeclare(QUEUE_NAME, true, false, false, args);

        System.out.println(" [*] Waiting for messages.");

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String msg = new String(delivery.getBody(), "UTF-8");
            System.out.println(" [x] Received '" + msg + "'");
            postFulfilmentMsgProcessor.process(msg);
        };

        ch.basicConsume(QUEUE_NAME, true, deliverCallback, consumerTag -> {});

    }


}
