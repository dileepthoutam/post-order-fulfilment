package com.dileep;

public class App {
    public static void main(String[] args) throws Exception {
        PostFulfilmentMsgProcessor postFulfilmentMsgProcessor = new PostFulfilmentMsgProcessor();
        IncomingMsgListener incomingMsgListener = new IncomingMsgListener(postFulfilmentMsgProcessor);

        incomingMsgListener.init();
    }
}
