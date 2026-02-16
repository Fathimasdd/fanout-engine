package com.example.fanoutengine.orchestrator;

import com.example.fanoutengine.config.SinkConfig;
import com.example.fanoutengine.sink.MockGrpcSink;
import com.example.fanoutengine.sink.MockMessageQueueSink;
import com.example.fanoutengine.sink.MockRestSink;
import com.example.fanoutengine.sink.MockWideColumnDbSink;
import com.example.fanoutengine.sink.Sink;
import com.example.fanoutengine.transform.JsonSinkTransformer;
import com.example.fanoutengine.transform.ProtobufSinkTransformer;
import com.example.fanoutengine.transform.RecordTransformer;
import com.example.fanoutengine.transform.WideColumnMapTransformer;
import com.example.fanoutengine.transform.XmlSinkTransformer;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Factory for creating sinks and transformers.
 * <p>
 * This allows adding new sink types without modifying the orchestrator.
 * Simply register a new sink/transformer pair via registerSinkFactory().
 */
public class SinkFactory {

    private static final SinkFactory INSTANCE = new SinkFactory();

    private final Map<SinkConfig.SinkType, Function<SinkConfig, Sink<?>>> sinkCreators = new HashMap<>();
    private final Map<SinkConfig.SinkType, Function<SinkConfig, RecordTransformer<?>>> transformerCreators = new HashMap<>();

    private SinkFactory() {
        // Register built-in sink types
        registerSinkFactory(SinkConfig.SinkType.REST,
                cfg -> new MockRestSink(cfg.getName(), cfg.getEndpoint()),
                cfg -> new JsonSinkTransformer());

        registerSinkFactory(SinkConfig.SinkType.GRPC,
                cfg -> new MockGrpcSink(cfg.getName(), cfg.getEndpoint()),
                cfg -> new ProtobufSinkTransformer());

        registerSinkFactory(SinkConfig.SinkType.MESSAGE_QUEUE,
                cfg -> new MockMessageQueueSink(cfg.getName(), cfg.getEndpoint()),
                cfg -> new XmlSinkTransformer());

        registerSinkFactory(SinkConfig.SinkType.WIDE_COLUMN_DB,
                cfg -> new MockWideColumnDbSink(cfg.getName(), cfg.getEndpoint()),
                cfg -> new WideColumnMapTransformer());
    }

    public static SinkFactory getInstance() {
        return INSTANCE;
    }

    /**
     * Register a new sink type. This allows extensibility without modifying the orchestrator.
     *
     * @param type           sink type
     * @param sinkCreator    function to create the sink
     * @param transformerCreator function to create the transformer
     */
    public void registerSinkFactory(SinkConfig.SinkType type,
                                    Function<SinkConfig, Sink<?>> sinkCreator,
                                    Function<SinkConfig, RecordTransformer<?>> transformerCreator) {
        sinkCreators.put(type, sinkCreator);
        transformerCreators.put(type, transformerCreator);
    }

    public Sink<?> createSink(SinkConfig config) {
        Function<SinkConfig, Sink<?>> creator = sinkCreators.get(config.getType());
        if (creator == null) {
            throw new IllegalArgumentException("Unsupported sink type: " + config.getType());
        }
        return creator.apply(config);
    }

    public RecordTransformer<?> createTransformer(SinkConfig config) {
        Function<SinkConfig, RecordTransformer<?>> creator = transformerCreators.get(config.getType());
        if (creator == null) {
            throw new IllegalArgumentException("Unsupported sink type: " + config.getType());
        }
        return creator.apply(config);
    }
}
