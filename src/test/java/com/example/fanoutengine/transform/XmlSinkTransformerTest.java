package com.example.fanoutengine.transform;

import com.example.fanoutengine.core.Record;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class XmlSinkTransformerTest {

    @Test
    void transformsRecordToXml() {
        XmlSinkTransformer transformer = new XmlSinkTransformer();
        Record record = new Record(Map.of("id", "1", "name", "Alice"));

        String xml = transformer.transform(record);

        assertTrue(xml.contains("<record>"));
        assertTrue(xml.contains("<id>1</id>"));
        assertTrue(xml.contains("<name>Alice</name>"));
        assertTrue(xml.contains("</record>"));
    }

    @Test
    void escapesXmlSpecialCharacters() {
        XmlSinkTransformer transformer = new XmlSinkTransformer();
        Record record = new Record(Map.of("value", "A & B < C > D"));

        String xml = transformer.transform(record);

        assertTrue(xml.contains("&amp;"));
        assertTrue(xml.contains("&lt;"));
        assertTrue(xml.contains("&gt;"));
    }
}
