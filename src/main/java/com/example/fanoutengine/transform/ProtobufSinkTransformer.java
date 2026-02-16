package com.example.fanoutengine.transform;

import com.example.fanoutengine.core.Record;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Transforms a Record into a Protobuf-like payload.
 * Currently serializes to JSON bytes - in production would use actual Protobuf.
 */
public class ProtobufSinkTransformer implements RecordTransformer<byte[]> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public byte[] transform(Record record) throws Exception {
        return objectMapper.writeValueAsBytes(record.getFields());
    }
}

