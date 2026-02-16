package com.example.fanoutengine.transform;

import com.example.fanoutengine.core.Record;

import java.util.Map;

/**
 * Transforms a Record into a map for wide-column databases.
 * Returns the fields map directly.
 */
public class WideColumnMapTransformer implements RecordTransformer<Map<String, Object>> {

    @Override
    public Map<String, Object> transform(Record record) {
        return record.getFields();
    }
}

