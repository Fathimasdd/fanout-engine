package com.example.fanoutengine.transform;

import com.example.fanoutengine.core.Record;

import java.util.Map;

/**
 * Transforms a Record into a simple XML document for legacy MQ sinks.
 */
public class XmlSinkTransformer implements RecordTransformer<String> {

    @Override
    public String transform(Record record) {
        StringBuilder sb = new StringBuilder();
        sb.append("<record>");
        for (Map.Entry<String, Object> entry : record.getFields().entrySet()) {
            String key = escapeXml(entry.getKey());
            String value = entry.getValue() == null ? "" : escapeXml(entry.getValue().toString());
            sb.append('<').append(key).append('>')
                    .append(value)
                    .append("</").append(key).append('>');
        }
        sb.append("</record>");
        return sb.toString();
    }

    private String escapeXml(String input) {
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}

