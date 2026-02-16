package com.example.fanoutengine.sink;

/**
 * Mock message queue sink that simulates publishing to a topic.
 */
public class MockMessageQueueSink implements Sink<String> {

    private final String name;
    private final String topic;

    public MockMessageQueueSink(String name, String topic) {
        this.name = name;
        this.topic = topic;
    }

    @Override
    public boolean send(String payload) throws Exception {
        // Simulate broker latency.
        Thread.sleep(2L);
        // In a real implementation this would publish to Kafka/RabbitMQ etc.
        return true;
    }

    @Override
    public String getName() {
        return name + "(MQ:" + topic + ")";
    }
}

