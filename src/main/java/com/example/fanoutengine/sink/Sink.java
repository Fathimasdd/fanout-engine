package com.example.fanoutengine.sink;

/**
 * Abstraction for a downstream sink.
 *
 * @param <T> payload type
 */
public interface Sink<T> {

    /**
     * Sends a payload to the sink.
     *
     * @param payload payload to send
     * @return true if successful, false otherwise
     * @throws Exception on fatal errors
     */
    boolean send(T payload) throws Exception;

    /**
     * Human readable name for logging / metrics.
     */
    String getName();
}

