package com.example.fanoutengine.transform;

import com.example.fanoutengine.core.Record;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonSinkTransformerTest {

    @Test
    void transformsRecordToJson() throws Exception {
        JsonSinkTransformer transformer = new JsonSinkTransformer();
        Record record = new Record(Map.of("id", 1, "name", "Alice"));

        String json = transformer.transform(record);

        assertTrue(json.contains("\"id\""));
        assertTrue(json.contains("\"name\""));
        assertTrue(json.contains("Alice"));
    }
}

