package com.example.fanoutengine.sink;

/**
 * Mock gRPC sink that simulates a streaming client.
 */
public class MockGrpcSink implements Sink<byte[]> {

    private final String name;
    private final String endpoint;

    public MockGrpcSink(String name, String endpoint) {
        this.name = name;
        this.endpoint = endpoint;
    }

    @Override
    public boolean send(byte[] payload) throws Exception {
        // Simulate network latency.
        Thread.sleep(3L);
        // In a real implementation this would write to a gRPC stream.
        return true;
    }

    @Override
    public String getName() {
        return name + "(gRPC:" + endpoint + ")";
    }
}

