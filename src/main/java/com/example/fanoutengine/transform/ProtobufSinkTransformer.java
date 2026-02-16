package com.example.fanoutengine.transform;

import com.example.fanoutengine.core.Record;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Simulates transforming a Record into a Protobuf payload.
 * <p>
 * For this exercise we simply serialize the record fields to a compact JSON byte[].
 * In a real system this would use generated Protobuf classes.
 */
public class ProtobufSinkTransformer implements RecordTransformer<byte[]> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public byte[] transform(Record record) throws Exception {
        return objectMapper.writeValueAsBytes(record.getFields());
    }
}

