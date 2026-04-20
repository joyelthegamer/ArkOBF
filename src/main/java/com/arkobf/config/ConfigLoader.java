package com.arkobf.config;

import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public class ConfigLoader {
    private static final Logger logger = LoggerFactory.getLogger(ConfigLoader.class);

    public ObfuscationConfig load(String configPath) {
        try (InputStream input = new FileInputStream(configPath)) {
            Yaml yaml = new Yaml(new Constructor(ObfuscationConfig.class));
            ObfuscationConfig config = yaml.load(input);
            logger.info("Configuration loaded successfully from: {}", configPath);
            return config;
        } catch (IOException e) {
            logger.error("Failed to load configuration from: {}", configPath, e);
            throw new RuntimeException("Failed to load configuration: " + e.getMessage(), e);
        }
    }
}
