package com.example.fanoutengine.transform;

import com.example.fanoutengine.core.Record;

import java.util.Map;

/**
 * Transforms a Record into a map suitable for wide-column databases.
 * <p>
 * For this exercise we simply return the fields map as-is.
 */
public class WideColumnMapTransformer implements RecordTransformer<Map<String, Object>> {

    @Override
    public Map<String, Object> transform(Record record) {
        return record.getFields();
    }
}

