package com.example.fanoutengine.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.File;
import java.io.IOException;

/**
 * Loads configuration from application.yaml or config.json.
 */
public final class ConfigLoader {

    private ConfigLoader() {
    }

    public static AppConfig load(String path) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            throw new IOException("Config file not found at " + file.getAbsolutePath());
        }
        if (path.endsWith(".yaml") || path.endsWith(".yml")) {
            ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(file, AppConfig.class);
        } else if (path.endsWith(".json")) {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(file, AppConfig.class);
        } else {
            throw new IOException("Unsupported config format (expected .yaml, .yml, or .json): " + path);
        }
    }
}

