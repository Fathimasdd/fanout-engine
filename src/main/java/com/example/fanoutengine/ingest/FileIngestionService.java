package com.example.fanoutengine.ingest;

import com.example.fanoutengine.config.AppConfig;
import com.example.fanoutengine.core.Record;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;

/**
 * Streams records from a flat file without loading it fully into memory.
 */
public class FileIngestionService {

    public void ingest(AppConfig config, BlockingQueue<Record> dispatchQueue) throws IOException, InterruptedException {
        String format = config.getInputFormat();
        if (format == null) {
            throw new IllegalArgumentException("inputFormat must be specified in config (csv or jsonl)");
        }
        switch (format.toLowerCase()) {
            case "csv" -> ingestCsv(config.getInputFilePath(), dispatchQueue);
            case "jsonl" -> ingestJsonl(config.getInputFilePath(), dispatchQueue);
            default -> throw new IllegalArgumentException("Unsupported inputFormat: " + format);
        }
    }

    private void ingestCsv(String path, BlockingQueue<Record> queue) throws IOException, InterruptedException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return;
            }
            String[] headers = headerLine.split(",");
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                Map<String, Object> fields = new HashMap<>();
                for (int i = 0; i < headers.length && i < parts.length; i++) {
                    fields.put(headers[i].trim(), parts[i]);
                }
                queue.put(new Record(fields));
            }
        }
    }

    private void ingestJsonl(String path, BlockingQueue<Record> queue) throws IOException, InterruptedException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8))) {
            String line;
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                @SuppressWarnings("unchecked")
                Map<String, Object> fields = mapper.readValue(line, Map.class);
                queue.put(new Record(fields));
            }
        }
    }
}

