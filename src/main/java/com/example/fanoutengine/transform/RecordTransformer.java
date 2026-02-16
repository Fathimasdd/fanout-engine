package com.example.fanoutengine.transform;

import com.example.fanoutengine.core.Record;

/**
 * Strategy interface for transforming internal records into sink-specific payloads.
 */
public interface RecordTransformer<T> {

    T transform(Record record) throws Exception;
}

