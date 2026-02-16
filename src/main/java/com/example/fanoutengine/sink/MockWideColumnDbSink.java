package com.example.fanoutengine.sink;

import java.util.Map;

/**
 * Mock wide-column DB sink that simulates asynchronous upserts.
 */
public class MockWideColumnDbSink implements Sink<Map<String, Object>> {

    private final String name;
    private final String table;

    public MockWideColumnDbSink(String name, String table) {
        this.name = name;
        this.table = table;
    }

    @Override
    public boolean send(Map<String, Object> payload) throws Exception {
        // Simulate storage latency.
        Thread.sleep(4L);
        // In a real implementation this would perform an async UPSERT.
        return true;
    }

    @Override
    public String getName() {
        return name + "(WideColumn:" + table + ")";
    }
}

