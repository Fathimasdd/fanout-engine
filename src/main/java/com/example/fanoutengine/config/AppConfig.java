package com.example.fanoutengine.config;

import java.util.List;

/**
 * Root configuration mapped from application.yaml or config.json.
 */
public class AppConfig {

    private String inputFilePath;
    private String inputFormat; // "csv" or "jsonl"
    private int producerBufferSize;
    private int maxRetries;
    private int metricsIntervalSeconds;
    private List<SinkConfig> sinks;

    public String getInputFilePath() {
        return inputFilePath;
    }

    public void setInputFilePath(String inputFilePath) {
        this.inputFilePath = inputFilePath;
    }

    public String getInputFormat() {
        return inputFormat;
    }

    public void setInputFormat(String inputFormat) {
        this.inputFormat = inputFormat;
    }

    public int getProducerBufferSize() {
        return producerBufferSize;
    }

    public void setProducerBufferSize(int producerBufferSize) {
        this.producerBufferSize = producerBufferSize;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    public int getMetricsIntervalSeconds() {
        return metricsIntervalSeconds;
    }

    public void setMetricsIntervalSeconds(int metricsIntervalSeconds) {
        this.metricsIntervalSeconds = metricsIntervalSeconds;
    }

    public List<SinkConfig> getSinks() {
        return sinks;
    }

    public void setSinks(List<SinkConfig> sinks) {
        this.sinks = sinks;
    }
}

