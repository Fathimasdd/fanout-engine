package com.example.fanoutengine.sink;

/**
 * Mock REST sink that simulates HTTP/2 POST requests.
 */
public class MockRestSink implements Sink<String> {

    private final String name;
    private final String endpoint;

    public MockRestSink(String name, String endpoint) {
        this.name = name;
        this.endpoint = endpoint;
    }

    @Override
    public boolean send(String payload) throws Exception {
        // Simulate network latency and occasional transient failure.
        Thread.sleep(5L);
        // In a real implementation, this would be an HTTP/2 POST.
        return true;
    }

    @Override
    public String getName() {
        return name + "(REST:" + endpoint + ")";
    }
}

