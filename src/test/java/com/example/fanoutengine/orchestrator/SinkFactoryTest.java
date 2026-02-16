package com.example.fanoutengine.orchestrator;

import com.example.fanoutengine.config.SinkConfig;
import com.example.fanoutengine.sink.Sink;
import com.example.fanoutengine.transform.RecordTransformer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SinkFactoryTest {

    @Test
    void createsRestSinkAndTransformer() {
        SinkFactory factory = SinkFactory.getInstance();
        SinkConfig config = new SinkConfig();
        config.setType(SinkConfig.SinkType.REST);
        config.setName("testRest");
        config.setEndpoint("http://test");

        Sink<?> sink = factory.createSink(config);
        RecordTransformer<?> transformer = factory.createTransformer(config);

        assertNotNull(sink);
        assertNotNull(transformer);
    }

    @Test
    void createsGrpcSinkAndTransformer() {
        SinkFactory factory = SinkFactory.getInstance();
        SinkConfig config = new SinkConfig();
        config.setType(SinkConfig.SinkType.GRPC);
        config.setName("testGrpc");
        config.setEndpoint("grpc://test");

        Sink<?> sink = factory.createSink(config);
        RecordTransformer<?> transformer = factory.createTransformer(config);

        assertNotNull(sink);
        assertNotNull(transformer);
    }

    @Test
    void createsMessageQueueSinkAndTransformer() {
        SinkFactory factory = SinkFactory.getInstance();
        SinkConfig config = new SinkConfig();
        config.setType(SinkConfig.SinkType.MESSAGE_QUEUE);
        config.setName("testMQ");
        config.setEndpoint("topic://test");

        Sink<?> sink = factory.createSink(config);
        RecordTransformer<?> transformer = factory.createTransformer(config);

        assertNotNull(sink);
        assertNotNull(transformer);
    }

    @Test
    void createsWideColumnDbSinkAndTransformer() {
        SinkFactory factory = SinkFactory.getInstance();
        SinkConfig config = new SinkConfig();
        config.setType(SinkConfig.SinkType.WIDE_COLUMN_DB);
        config.setName("testDB");
        config.setEndpoint("table://test");

        Sink<?> sink = factory.createSink(config);
        RecordTransformer<?> transformer = factory.createTransformer(config);

        assertNotNull(sink);
        assertNotNull(transformer);
    }
}
