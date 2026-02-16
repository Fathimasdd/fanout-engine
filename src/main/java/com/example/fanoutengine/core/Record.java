package com.example.fanoutengine.core;

import java.util.Map;

/**
 * Internal canonical representation of a record.
 */
public class Record {

    private final Map<String, Object> fields;

    public Record(Map<String, Object> fields) {
        this.fields = Map.copyOf(fields);
    }

    public Map<String, Object> getFields() {
        return fields;
    }

    @Override
    public String toString() {
        return "Record{" +
                "fields=" + fields +
                '}';
    }
}

