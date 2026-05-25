package com.dileep;

public class FulfilmentProperties {

    public String getRabbitHost() {
        return read("RABBITMQ_HOST", "rabbitmq.host", "localhost");
    }

    public int getRabbitPort() {
        return Integer.parseInt(read("RABBITMQ_PORT", "rabbitmq.port", "5672"));
    }

    public String getReceiptOutputDir() {
        return read("RECEIPT_OUTPUT_DIR", "receipt.output.dir", "target/receipts");
    }

    private String read(String environmentKey, String systemPropertyKey, String defaultValue) {
        String environmentValue = System.getenv(environmentKey);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }

        String systemPropertyValue = System.getProperty(systemPropertyKey);
        if (systemPropertyValue != null && !systemPropertyValue.isBlank()) {
            return systemPropertyValue;
        }

        return defaultValue;
    }
}
