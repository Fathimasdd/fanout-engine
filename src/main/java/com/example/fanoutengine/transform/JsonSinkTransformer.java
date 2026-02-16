package com.example.fanoutengine.transform;

import com.example.fanoutengine.core.Record;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Transforms a Record into a JSON string for REST API sinks.
 */
public class JsonSinkTransformer implements RecordTransformer<String> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String transform(Record record) throws Exception {
        return objectMapper.writeValueAsString(record.getFields());
    }
}

